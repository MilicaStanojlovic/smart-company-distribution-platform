package com.example.Backend.dto.heartbeat;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class HeartbeatDTO {
    private String type;
    private Long id;
    private Long timestamp;

}
