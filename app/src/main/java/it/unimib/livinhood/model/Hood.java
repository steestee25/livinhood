package it.unimib.livinhood.model;

public class Hood {
    private String city;
    private String name;
    private double lat;
    private double lon;

    public Hood() {
    }

    public Hood(String city, String name, double lat, double lon) {
        this.city = city;
        this.name = name;
        this.lat = lat;
        this.lon = lon;
    }

    public String getCity() {
        return city;
    }

    public String getName() {
        return name;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getLat() {
        return lat;
    }

    public void setLat(double lat) {
        this.lat = lat;
    }

    public double getLon() {
        return lon;
    }

    public void setLon(double lon) {
        this.lon = lon;
    }
}