package com.workshop.statepattern;

import com.workshop.statepattern.server.WebServer;

/**
 * Main — Entry point for the State Pattern Workshop.
 *
 * Upgraded to Full-Stack: We now run a Java HTTP Server that handles
 * State Pattern transitions and serves a dynamic Frontend Page.
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("=======================================================");
        System.out.println("   STATE PATTERN WORKSHOP — Full-Stack Edition         ");
        System.out.println("=======================================================");

        try {
            WebServer server = new WebServer();
            server.start();
        } catch (Exception e) {
            System.err.println("Failed to start server: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
