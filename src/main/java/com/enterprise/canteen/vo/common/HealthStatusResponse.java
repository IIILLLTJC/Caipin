package com.enterprise.canteen.vo.common;

import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class HealthStatusResponse {

    private String applicationName;
    private String status;
    private String dbStatus;
    private String redisStatus;
    private LocalDateTime serverTime;
}
