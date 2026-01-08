package com.udacity.catpoint.data;

import com.google.common.collect.ComparisonChain;

import java.util.Objects;
import java.util.UUID;

/**
 * Represents a security sensor.
 */
public class Sensor implements Comparable<Sensor> {

    private UUID id;
    private String name;
    private boolean isActive;
    private SensorType type;

    public Sensor(String name, SensorType type) {
        this.name = name;
        this.type = (type != null) ? type : SensorType.DOOR; // default to DOOR if null
        this.id = UUID.randomUUID();
        this.isActive = false;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Sensor)) return false;
        Sensor other = (Sensor) o;
        return id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }


    public boolean getActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        this.isActive = active;
    }

    public SensorType getType() {
        return type;
    }

    public void setType(SensorType type) {
        this.type = type;
    }

    @Override
    public int compareTo(Sensor other) {
        String thisTypeStr = (this.type != null) ? this.type.toString() : "";
        String otherTypeStr = (other.type != null) ? other.type.toString() : "";

        return ComparisonChain.start()
                .compare(this.name, other.name)
                .compare(thisTypeStr, otherTypeStr)
                .compare(this.id, other.id)
                .result();
    }

}
