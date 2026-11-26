package main

import (
	"encoding/json"
	"fmt"
	"os"
)

type Config struct {
	TestVehicleID int  `json:"test_vehicle_id"`
	UseConfigID   bool `json:"use_config_id"`
}

func LoadConfig(filename string) (Config, error) {
	var config Config

	configFile, err := os.ReadFile(filename)
	if err != nil {
		return config, fmt.Errorf("No configuration file named %s: %w", filename, err)
	}

	err = json.Unmarshal(configFile, &config)
	if err != nil {
		return config, fmt.Errorf("Error while parsing json: %w", err)
	}

	return config, nil
}
