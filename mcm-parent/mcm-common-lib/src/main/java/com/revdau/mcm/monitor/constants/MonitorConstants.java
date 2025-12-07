package com.revdau.mcm.monitor.constants;
public class MonitorConstants {

    private MonitorConstants() {
    }

    public static final String TUNNEL_AVAILABILITY_FILE_NAME = "tunnelAvailability.json";
    public static final String TUNNEL_RX_FILE_NAME = "tunnelRx.json";
    public static final String TUNNEL_BY_TUNNEL_ID_FILE_NAME = "byTunnelId.json";

    public static final String ROUTER_AVAILABILITY_FILE_NAME = "routerAvailability.json";
    public static final String ROUTER_RX_TX_BY_ROUTER_ID_FILE_NAME = "routerRxTxByRouterId.json";
    public static final String ROUTER_STATUS_BY_ROUTER_ID_FILE_NAME = "routerStatusById.json";

    public static final String ROUTER_CPU_FILE_NAME = "routerCpu.json";
    public static final String ROUTER_MEMORY_FILE_NAME = "routerMemory.json";

    public static final String ROUTER_MEMORY_BY_ROUTER_ID_FILE_NAME = "router/memoryByRouterId.json";
    public static final String ROUTER_CPU_BY_ROUTER_ID_FILE_NAME = "router/cpuByRouterId.json";


    public static final String TUNNEL_STATUS_INDEX = "tunnel-status-index";
    public static final String TUNNEL_LATENCY_INDEX = "tunnel-latency-index";
    public static final String TUNNEL_TX_INDEX = "tunnel-tx-index";
    public static final String TUNNEL_RX_INDEX = "tunnel-rx-index";

    public static final String ROUTER_STATUS_INDEX = "router-status-index";

    public static final String ROUTER_CPU_INDEX = "router-cpu-index";
    public static final String ROUTER_MEMORY_INDEX = "router-memory-index";

    public static final Integer QUERY_PAGE_SIZE = 10000;


}