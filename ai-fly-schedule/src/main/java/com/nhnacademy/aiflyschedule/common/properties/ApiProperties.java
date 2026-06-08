package com.nhnacademy.aiflyschedule.common.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "data-go-kr.api")
public class ApiProperties {
    private String url;
    private String serviceKey;
}
