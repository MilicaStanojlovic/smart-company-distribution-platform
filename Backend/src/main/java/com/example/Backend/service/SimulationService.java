package com.example.Backend.service;

import com.example.Backend.domain.Factory;
import com.example.Backend.domain.FactoryProduction;
import com.example.Backend.domain.Vehicle;
import com.example.Backend.domain.Warehouse;
import com.example.Backend.domain.enums.VehicleStatus;
import com.example.Backend.dto.factory.FactoryProductionDTO;
import com.example.Backend.dto.heartbeat.HeartbeatDTO;
import com.example.Backend.dto.product.ProductionChartPointDTO;
import com.example.Backend.dto.product.ProductionStatsDTO;
import com.example.Backend.dto.vehicle.TelemetryDTO;
import com.example.Backend.dto.vehicle.VehicleGraphDataDTO;
import com.example.Backend.dto.warehouse.TemperatureGraphDataDTO;
import com.example.Backend.repository.*;
import com.example.Backend.service.interfaces.ISimulationService;
import com.influxdb.client.InfluxDBClient;
import com.influxdb.client.InfluxDBClientFactory;
import com.influxdb.client.WriteApiBlocking;
import com.influxdb.client.domain.WritePrecision;
import com.influxdb.client.write.Point;
import com.influxdb.query.FluxRecord;
import com.influxdb.query.FluxTable;
import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.time.Instant;
import java.util.ArrayList;
import com.example.Backend.dto.warehouse.WarehouseSectorTelemetryDTO;

@Service
public class SimulationService implements ISimulationService {

    @Autowired private VehicleRepository vehicleRepository;
    @Autowired private WarehouseSectorRepository warehouseSectorRepository;
    @Autowired private FactoryRepository factoryRepository;
    @Autowired private FactoryProductionRepository factoryProductionRepository;
    @Autowired private WarehouseRepository warehouseRepository;

    @Value("${influxdb.url}") private String url;
    @Value("${influxdb.token}") private String token;
    @Value("${influxdb.org}") private String org;
    @Value("${influxdb.bucket}") private String bucket;

    private InfluxDBClient influxDBClient;

    @PostConstruct
    public void init() {
        this.influxDBClient = InfluxDBClientFactory.create(url, token.toCharArray(), org, bucket);
    }

    @Override
    @Transactional
    public void processTelemetry(TelemetryDTO dto) {
        System.out.println("JAVA PRIMILA: Lat=" + dto.getLatitude() + " Lon=" + dto.getLongitude());

        // 1. Odredimo status
        VehicleStatus status = "DRIVING".equals(dto.getStatus())
                ? VehicleStatus.BUSY
                : VehicleStatus.AVAILABLE;

        // 2. KORISTIMO DIREKTAN UPIT (Umesto findById + save)
        vehicleRepository.updateLocation(
                (long) dto.getVehicleId(),
                dto.getLatitude(),
                dto.getLongitude(),
                status
        );

        // 3. InfluxDB deo ostaje isti (on radi odlično)
        Point point = Point.measurement("vehicle_telemetry")
                .addTag("vehicle_id", String.valueOf(dto.getVehicleId()))
                .addField("latitude", dto.getLatitude())
                .addField("longitude", dto.getLongitude())
                .addField("speed", dto.getSpeed())
                .addField("distance", dto.getDistanceTraveled())
                .time(Instant.now(), WritePrecision.MS);

        influxDBClient.getWriteApiBlocking().writePoint(point);
    }

    @Override
    public List<Vehicle> getOnlineVehicles() {
        return vehicleRepository.findByIsOnlineTrue();
    }

    @Override
    public List<VehicleGraphDataDTO> getVehicleDistanceHistory(Long vehicleId, String period, String from, String to) {
        String startRange = "-7d";
        String stopRange = "now()";
        String windowPeriod = "1d"; // Podrazumevano za 1W i 1M

        // 1. Dinamička logika za windowPeriod i startRange prema specifikaciji
        if ("1W".equals(period)) {
            startRange = "-7d";
            windowPeriod = "1d"; // Dnevno
        } else if ("1M".equals(period)) {
            startRange = "-30d";
            windowPeriod = "1d"; // Dnevno
        } else if ("3M".equals(period)) {
            startRange = "-90d";
            windowPeriod = "1w"; // Nedeljno
        } else if ("6M".equals(period)) {
            startRange = "-180d";
            windowPeriod = "1w"; // Nedeljno
        } else if ("1Y".equals(period)) {
            startRange = "-365d";
            windowPeriod = "1mo"; // Mesečno
        } else if ("CUSTOM".equals(period) && from != null && to != null) {
            // 2. Validacija: Razlika ne sme biti veća od godinu dana
            Instant startInstant = Instant.parse(from);
            Instant endInstant = Instant.parse(to);
            long daysBetween = java.time.Duration.between(startInstant, endInstant).toDays();

            if (daysBetween > 365) {
                throw new RuntimeException("Period pretrage ne sme biti duži od godinu dana!");
            }

            startRange = "time(v: \"" + from + "\")";
            stopRange = "time(v: \"" + to + "\")";
            windowPeriod = (daysBetween <= 45) ? "1d" : (daysBetween <= 180 ? "1w" : "1mo");
        }

        // 3. FLUX UPIT: Koristimo fn: sum jer Go simulator šalje distancu između dva tačke
        String query = String.format(
                "from(bucket: \"%s\") " +
                        "|> range(start: %s, stop: %s) " +
                        "|> filter(fn: (r) => r[\"_measurement\"] == \"vehicle_telemetry\") " +
                        "|> filter(fn: (r) => r[\"vehicle_id\"] == \"%d\") " +
                        "|> filter(fn: (r) => r[\"_field\"] == \"distance\") " +
                        "|> aggregateWindow(every: %s, fn: sum, createEmpty: true) " + // Ključno: fn: sum
                        "|> yield(name: \"total_distance\")",
                bucket,
                startRange.startsWith("-") ? startRange : startRange,
                stopRange,
                vehicleId,
                windowPeriod
        );

        List<FluxTable> tables = influxDBClient.getQueryApi().query(query, org);
        List<VehicleGraphDataDTO> result = new ArrayList<>();

        for (FluxTable table : tables) {
            for (FluxRecord record : table.getRecords()) {
                if (record.getValue() != null) {
                    // Skraćujemo labelu na YYYY-MM-DD radi lepšeg prikaza na frontu
                    String timeLabel = record.getTime().toString().substring(0, 10);
                    Double val = Double.valueOf(record.getValue().toString());
                    result.add(new VehicleGraphDataDTO(timeLabel, val));
                }
            }
        }
        return result;
    }

    public void processWarehouseTelemetry(WarehouseSectorTelemetryDTO dto) {
        Long sectorId = dto.getSectorId();
        //System.out.println(">>> PRIMLJEN IoT PODATAK: Sektor ID" + dto.getSectorId() +" Name "+dto.getSectorName()+" WID "+ dto.getWarehouseId() + ", Temp: " + dto.getTemperature());
        // Postgres: last value
        if (sectorId != null) {
            warehouseSectorRepository.findById(sectorId).ifPresent(sector -> {
                sector.setLastTemperature(dto.getTemperature());
                sector.setLastMeasuredAt(LocalDateTime.now());
                warehouseSectorRepository.save(sector);
            });
        }

        // Influx: all measurements
        Double temp = dto.getTemperature() != null ? dto.getTemperature() : 0.0;

        Point point = Point.measurement("warehouse_sector_telemetry")
                .addTag("warehouse_id", String.valueOf(dto.getWarehouseId()))
                .addTag("sector_id", String.valueOf(dto.getSectorId()))
                .addField("sector_name", dto.getSectorName() != null ? dto.getSectorName() : "")
                .addField("temperature", temp)
                .addField("status", dto.getStatus() != null ? dto.getStatus() : "ONLINE")
                .time(Instant.now(), WritePrecision.MS);

        influxDBClient.getWriteApiBlocking().writePoint(point);
    }

    public void processHeartbeat(HeartbeatDTO dto) {

        if(dto.getType().equals("warehouse")) {

            Warehouse w = warehouseRepository
                    .findById(dto.getId())
                    .orElseThrow();

            w.setIsOnline(true);
            w.setLastHeartbeat(LocalDateTime.now());

            warehouseRepository.save(w);
        }
        else if(dto.getType().equals("factory")) {

            Factory f = factoryRepository
                    .findById(dto.getId())
                    .orElseThrow();

            f.setIsOnline(true);
            f.setLastHeartbeat(LocalDateTime.now());

            factoryRepository.save(f);
        }
        else if(dto.getType().equals("vehicle")) {
            vehicleRepository.updateHeartbeat(dto.getId());
        }

        Point point = Point.measurement("heartbeat")
                .addTag("type", dto.getType())
                .addTag("id", String.valueOf(dto.getId()))
                .addField("online", true)
                .time(Instant.now(), WritePrecision.MS);

        influxDBClient.getWriteApiBlocking().writePoint(point);
    }

    @Override
    @Transactional
    public void processProduction(FactoryProductionDTO dto) {
        Factory factory = factoryRepository.findById(dto.getFactoryId())
                .orElseThrow(() -> new RuntimeException("Factory not found"));

        dto.getProducedQuantities().forEach((productId, newQuantity) -> {
            FactoryProduction production = factoryProductionRepository
                    .findByFactoryIdAndProductId(dto.getFactoryId(), productId)
                    .orElse(new FactoryProduction());

            if (production.getId() == null) {
                production.setFactoryId(dto.getFactoryId());
                production.setProductId(productId);
                production.setQuantity(newQuantity);
            } else {
                production.setQuantity(production.getQuantity() + newQuantity);
            }

            production.setProductionTime(LocalDateTime.now());

            factoryProductionRepository.save(production);
        });

        //factory.setLastHeartbeat(LocalDateTime.now());
        //factory.setIsOnline(true);
        //factoryRepository.save(factory);

        WriteApiBlocking writeApi = influxDBClient.getWriteApiBlocking();
        dto.getProducedQuantities().forEach((productId, quantity) -> {
            Point point = Point.measurement("factory_production")
                    .addTag("factory_id", String.valueOf(dto.getFactoryId()))
                    .addTag("product_id", String.valueOf(productId))
                    .addField("quantity", quantity)
                    .time(Instant.now(), WritePrecision.MS);
            writeApi.writePoint(point);
        });
    }


    @Scheduled(fixedRate = 10000)
    public void checkFactoriesHeartbeat() {
        List<Factory> factories = factoryRepository.findAll();

        for (Factory f : factories) {
            if (f.getLastHeartbeat() == null) continue;

            if (f.getLastHeartbeat().isBefore(LocalDateTime.now().minusSeconds(60))) {
                f.setIsOnline(false);
                factoryRepository.save(f);

                Point offlinePoint = Point.measurement("heartbeat")
                        .addTag("type", "factory")
                        .addTag("id", String.valueOf(f.getId()))
                        .addField("online", false) //
                        .time(Instant.now(), WritePrecision.MS);
                influxDBClient.getWriteApiBlocking().writePoint(offlinePoint);
            }
        }
    }


    @Override
    public ProductionStatsDTO getProductionHistory(Long factoryId, Long productId, String period, String from, String to) {
        String startRange = "-7d";
        String windowPeriod = "1d";

        if ("1M".equals(period)) {
            startRange = "-30d";
            windowPeriod = "1d";
        } else if ("3M".equals(period)) {
            startRange = "-90d";
            windowPeriod = "1w";
        } else if ("6M".equals(period)) {
            startRange = "-180d";
            windowPeriod = "1w";
        } else if ("1Y".equals(period)) {
            startRange = "-365d";
            windowPeriod = "1mo";
        } else if ("CUSTOM".equals(period) && from != null && to != null) {
            startRange = from + "T00:00:00Z"; // Influx format
            windowPeriod = "1d";
        }

        String query = String.format(
                "from(bucket: \"%s\") |> range(start: %s, stop: %s) " +
                        "|> filter(fn: (r) => r[\"_measurement\"] == \"factory_production\") " +
                        "|> filter(fn: (r) => r[\"factory_id\"] == \"%d\") " +
                        "|> filter(fn: (r) => r[\"product_id\"] == \"%d\") " +
                        "|> aggregateWindow(every: %s, fn: sum, createEmpty: true) ",
                bucket, startRange, "CUSTOM".equals(period) ? to : "now()", factoryId, productId, windowPeriod
        );

        List<FluxTable> tables = influxDBClient.getQueryApi().query(query, org);
        List<ProductionChartPointDTO> series = new ArrayList<>();
        long totalInPeriod = 0L;

        for (FluxTable table : tables) {
            for (FluxRecord record : table.getRecords()) {
                Object val = record.getValue();
                long longVal = (val != null) ? ((Number) val).longValue() : 0L;

                String label = record.getTime().toString().substring(0, 10);

                series.add(new ProductionChartPointDTO(label, longVal));
                totalInPeriod += longVal;
            }
        }

        return new ProductionStatsDTO(totalInPeriod, series);
    }
    @Override
    public List<TemperatureGraphDataDTO> getSectorTemperatureHistory(Long warehouseId, Long sectorId, String period, String from, String to) {
        String startRange = "-7d";
        String windowPeriod = "1d";

        switch (period) {
            case "7D":
                startRange = "-7d";
                windowPeriod = "1d"; // Svaki dan
                break;
            case "1M":
                startRange = "-30d";
                windowPeriod = "1d"; // Svaki dan
                break;
            case "3M":
                startRange = "-90d";
                windowPeriod = "1w"; // Svake nedelje
                break;
            case "6M":
                startRange = "-180d";
                windowPeriod = "1w"; // Svake nedelje
                break;
            case "1Y":
                startRange = "-365d";
                windowPeriod = "1mo"; // Svakog meseca
                break;
            case "CUSTOM":
                startRange = from.contains("T") ? from : from + "T00:00:00Z";
                // Dinamička granulacija za CUSTOM range
                windowPeriod = "1d";
                break;
        }
        String range;

        if ("CUSTOM".equals(period) && from != null && to != null) {
            range = String.format(
                    "|> range(start: time(v: \"%s\"), stop: time(v: \"%s\")) ",
                    from, to
            );
        } else {
            range = String.format("|> range(start: %s) ", startRange);
        }
//        String query = String.format(
//                "from(bucket: \"%s\") " +
//                        "|> range(start: %s %s) " +
//                        "|> filter(fn: (r) => r[\"_measurement\"] == \"warehouse_sector_telemetry\") " +
//                        "|> filter(fn: (r) => r[\"sector_id\"] == \"%d\") " +
//                        "|> filter(fn: (r) => r[\"_field\"] == \"temperature\") " +
//                        "|> aggregateWindow(every: %s, fn: mean, createEmpty: false) " +
//                        "|> yield(name: \"mean\")",
//                bucket,
//                startRange.startsWith("-") ? startRange : "time(v: \"" + startRange + "\")",
//                (to != null && !period.equals("7D")) ? ", stop: time(v: \"" + to + "T23:59:59Z\")" : "",
//                sectorId,
//                windowPeriod
//        );
        String query =
                "from(bucket: \"" + bucket + "\") " +
                        range +
                        "|> filter(fn: (r) => r[\"_measurement\"] == \"warehouse_sector_telemetry\") " +
                        "|> filter(fn: (r) => r[\"sector_id\"] == \"" + sectorId + "\") " +
                        "|> filter(fn: (r) => r[\"_field\"] == \"temperature\") " +
                        "|> aggregateWindow(every: " + windowPeriod + ", fn: mean, createEmpty: false) " +
                        "|> yield(name: \"mean\")";
//        // Logika za grupisanje prema zahtevu iz specifikacije

        /*if ("1M".equals(period)) {
            startRange = "-30d";
            windowPeriod = "1d";
        } else if ("3M".equals(period)) {
            startRange = "-90d";
            windowPeriod = "1w"; // Prikaz po nedeljama za duže periode
        } else if ("6M".equals(period)) {
            startRange = "-180d";
            windowPeriod = "1w";
        } else if ("1Y".equals(period)) {
            startRange = "-365d";
            windowPeriod = "1mo"; // Prikaz po mesecima
        } else if ("CUSTOM".equals(period) && from != null && to != null) {
            startRange = from.contains("T") ? from : from + "T00:00:00Z";
            windowPeriod = "1d";
        }

        // FLUX UPIT: Računamo prosečnu temperaturu (fn: mean)
        String query = String.format(
                "from(bucket: \"%s\") " +
                        "|> range(start: %s) " +
                        "|> filter(fn: (r) => r[\"_measurement\"] == \"warehouse_sector_telemetry\") " +
                        "|> filter(fn: (r) => r[\"sector_id\"] == \"%d\") " +
                        "|> filter(fn: (r) => r[\"_field\"] == \"temperature\") " +
                        "|> aggregateWindow(every: %s, fn: mean, createEmpty: false) " +
                        "|> yield(name: \"mean\")",
                bucket,
                startRange.startsWith("-") ? startRange : "time(v: \"" + startRange + "\"), stop: time(v: \"" + to + "T23:59:59Z\")",
                sectorId,
                windowPeriod
        );
        */
        List<FluxTable> tables = influxDBClient.getQueryApi().query(query, org);
        List<TemperatureGraphDataDTO> result = new ArrayList<>();

        for (FluxTable table : tables) {
            for (FluxRecord record : table.getRecords()) {
                // Formatiranje labele: uzimamo samo datum bez sati radi lepšeg prikaza na grafiku
                String timeLabel = record.getTime().toString().substring(0, 10);
                Double val = (Double) record.getValue();
                result.add(new TemperatureGraphDataDTO(timeLabel, val));
            }
        }
        return result;
    }

    @Scheduled(fixedRate = 30000) // svakih 30 sekundi
    public void checkOfflineWarehouses() {

        List<Warehouse> warehouses = warehouseRepository.findAll();

        LocalDateTime now = LocalDateTime.now();

        for (Warehouse w : warehouses) {

            if (w.getLastHeartbeat() == null)
                continue;

            long seconds = Duration.between(
                    w.getLastHeartbeat(),
                    now
            ).getSeconds();

            if (seconds > 60 && Boolean.TRUE.equals(w.getIsOnline())) {

                w.setIsOnline(false);
                warehouseRepository.save(w);

                System.out.println(
                        "Warehouse " + w.getId() + " set OFFLINE");
            }
        }
    }
}
