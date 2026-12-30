package com.example.m4mod.client;

import java.util.ArrayList;
import java.util.List;

/** Состояние анимаций на клиенте. Значения *O - с прошлого тика (для плавности). */
public class GunState {
    public static float aim, aimO, sprint, sprintO, recoil, recoilO;
    public static int flash, inspect, boltTicks, cycle;
    public static final int CYCLE_TICKS = 24;
    public static float flashRoll;
    public static final int INSPECT_TICKS = 60;
    public static final List<int[]> shells = new ArrayList<>();  // {возраст, разброс}
}
