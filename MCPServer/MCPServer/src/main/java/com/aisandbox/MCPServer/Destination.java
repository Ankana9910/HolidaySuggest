package com.aisandbox.MCPServer;

public class Destination {
 public String name;
    public String country;
    public double idealTemp;
    public String climate;

    public Destination(String name, String country, double idealTemp, String climate) {
        this.name = name;
        this.country = country;
        this.idealTemp = idealTemp;
        this.climate = climate;
    }
}