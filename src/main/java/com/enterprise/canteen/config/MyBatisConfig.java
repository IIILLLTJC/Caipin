package com.enterprise.canteen.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@MapperScan("com.enterprise.canteen.mapper")
public class MyBatisConfig {
}
