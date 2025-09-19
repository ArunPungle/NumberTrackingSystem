package com.data.util;

import java.time.Instant;

public class SnowflakeIdGenerator {
	private final long nodeId;
	private final long epoch = 1672531200000L; // 2023-01-01
	private final int nodeIdBits = 10;
	private final int sequenceBits = 12;
	private final long maxNodeId = (1L << nodeIdBits) - 1;
	private final long sequenceMask = (1L << sequenceBits) - 1;

	private long lastTimestamp = -1L;
	private long sequence = 0L;

	public SnowflakeIdGenerator(long nodeId) {
		if (nodeId < 0 || nodeId > maxNodeId)
			throw new IllegalArgumentException("nodeId out of range");
		this.nodeId = nodeId;
	}

	public synchronized long nextId() {
		long ts = currentTimeMillis();
		if (ts < lastTimestamp) {
			ts = waitUntil(lastTimestamp);
		}

		if (ts == lastTimestamp) {
			sequence = (sequence + 1) & sequenceMask;
			if (sequence == 0) {
				ts = tilNextMillis(lastTimestamp);
			}
		} else {
			sequence = 0L;
		}

		lastTimestamp = ts;

		long tsPart = (ts - epoch) & ((1L << 41) - 1);
		return (tsPart << (nodeIdBits + sequenceBits)) | (nodeId << sequenceBits) | sequence;
	}

	private long tilNextMillis(long lastTs) {
		long t = currentTimeMillis();
		while (t <= lastTs)
			t = currentTimeMillis();
		return t;
	}

	private long waitUntil(long ts) {
		long t = currentTimeMillis();
		while (t <= ts) {
			try {
				Thread.sleep(1);
			} catch (InterruptedException ignored) {
			}
			t = currentTimeMillis();
		}
		return t;
	}

	private long currentTimeMillis() {
		return Instant.now().toEpochMilli();
	}

	public synchronized String nextTrackingNumberBase36() {
		long id = nextId();
		String base36 = Long.toString(id, 36).toUpperCase();
		return base36.length() > 16 ? base36.substring(0, 16) : base36;
	}
}
