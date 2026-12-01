package com.controllers;

import com.model.ReliefRequest;

public class SelectedRequest {
    private static ReliefRequest current;

    public static ReliefRequest get() { return current; }
    public static void set(ReliefRequest request) { current = request; }
}