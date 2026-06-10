package com.nhnacademy.aiflyschedule.common.config;

import com.nhnacademy.aiflyschedule.common.properties.ApiProperties;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class RestClientConfigTest {

    @Autowired
    private RestClient restClient;

    @Autowired
    private ApiProperties apiProperties;

    @Test
    void restClientBeanTest() {
        assertThat(restClient).isNotNull();
    }

    @Test
    void apiPropertiesBean() {
        assertThat(apiProperties).isNotNull();
        assertThat(apiProperties.getUrl()).isNotBlank();
        assertThat(apiProperties.getServiceKey()).isNotBlank();
    }

}