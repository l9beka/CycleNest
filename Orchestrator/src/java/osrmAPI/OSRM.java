/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package osrmAPI;

/**
 *
 * @author young
 */
public class OSRM {

    private String code;
    private double[][] distances;
    private Destination[] destinations;
    private Destination[] sources;

    public OSRM() {
    }

    public String getCode() {
        return code;
    }

    public void setCode(String value) {
        this.code = value;
    }

    public double[][] getDistances() {
        return distances;
    }

    public void setDistances(double[][] value) {
        this.distances = value;
    }

    public Destination[] getDestinations() {
        return destinations;
    }

    public void setDestinations(Destination[] value) {
        this.destinations = value;
    }

    public Destination[] getSources() {
        return sources;
    }

    public void setSources(Destination[] value) {
        this.sources = value;
    }

    public static class Destination {

        private String hint;
        private double[] location;
        private String name;
        private double distance;

        public String getHint() {
            return hint;
        }

        public void setHint(String value) {
            this.hint = value;
        }

        public double[] getLocation() {
            return location;
        }

        public void setLocation(double[] value) {
            this.location = value;
        }

        public String getName() {
            return name;
        }

        public void setName(String value) {
            this.name = value;
        }

        public double getDistance() {
            return distance;
        }

        public void setDistance(double value) {
            this.distance = value;
        }
    }
}
