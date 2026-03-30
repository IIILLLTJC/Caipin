package com.enterprise.canteen.vo.common;

import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PingResponse {

    private String message;
    private String profile;
    private LocalDateTime serverTime;
}
