package com.data.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.data.util.SnowflakeIdGenerator;

@Configuration
public class AppConfig {
	
	@Value("${tracker.node-id:1}")
	private long nodeId;
	
	@Bean
	public SnowflakeIdGenerator idGenerator() {
		return new SnowflakeIdGenerator(nodeId);
	}

}
