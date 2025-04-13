package org.nl.utwente.soa.insight.models;

public class BasicDeployedEnvironment {
    private String resultIp;
    private int resultPort;

    public BasicDeployedEnvironment(String resultIp, int resultPort) {
        this.resultIp = resultIp;
        this.resultPort = resultPort;
    }

    public String getResultIp() {
        return resultIp;
    }

    public int getResultPort() {
        return resultPort;
    }
}
