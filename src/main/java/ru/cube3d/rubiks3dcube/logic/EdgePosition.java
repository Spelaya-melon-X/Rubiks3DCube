package ru.cube3d.rubiks3dcube.logic;


public enum EdgePosition {
    UP(0),
    DOWN(1),
    LEFT(2),
    RIGHT(3),
    FRONT(4),
    BACK(5);

    final int edgeNumber;

    EdgePosition(int edgeNumber) {
        this.edgeNumber = edgeNumber;
    }

    public int getEdgeNumber() {
        return edgeNumber;
    }

}
