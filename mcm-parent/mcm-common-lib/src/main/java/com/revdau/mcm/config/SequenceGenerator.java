package com.revdau.mcm.config;

import java.util.concurrent.atomic.AtomicLong;

import org.springframework.context.annotation.Configuration;

import lombok.extern.slf4j.Slf4j;

@Configuration
@Slf4j
public class SequenceGenerator {

	private final AtomicLong nameCounter = new AtomicLong(System.currentTimeMillis());

	public Long getNext() {
		return nameCounter.getAndIncrement();
	}

}
