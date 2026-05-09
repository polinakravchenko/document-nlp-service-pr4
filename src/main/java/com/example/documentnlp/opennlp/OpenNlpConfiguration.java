package com.example.documentnlp.opennlp;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(OpenNlpProperties.class)
public class OpenNlpConfiguration {
}
