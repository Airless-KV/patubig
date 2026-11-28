package com.patubig;

import com.patubig.ui.PatubigCLI;

/**
 * Main application entry point for Patubig.
 * Agricultural water distribution and rotational scheduling system.
 */
public class Main {
    public static void main(String[] args) {
        PatubigCLI cli = new PatubigCLI();
        cli.start();
    }
}
