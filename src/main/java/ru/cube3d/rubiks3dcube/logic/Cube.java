package ru.cube3d.rubiks3dcube.logic;

public interface Cube {

    void up(RotateDirection direction);

    void down(RotateDirection direction);

    void left(RotateDirection direction);

    void right(RotateDirection direction);

    void front(RotateDirection direction);

    void back(RotateDirection direction);
}
