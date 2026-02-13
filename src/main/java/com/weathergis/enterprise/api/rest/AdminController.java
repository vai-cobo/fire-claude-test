package com.weathergis.enterprise.api.rest;

import org.springframework.web.bind.annotation.*;

import java.io.BufferedReader;
import java.io.InputStreamReader;

/**
 * Admin Controller
 *
 * CRITICAL VULNERABILITIES:
 * - Command injection (OS command execution)
 * - No authentication/authorization
 * - Arbitrary system command execution
 * - Information disclosure
 */
@RestController
@RequestMapping(value = "/api/admin")
@SuppressWarnings("deprecation")
public class AdminController {

    /**
     * CRITICAL COMMAND INJECTION: Execute arbitrary system commands
     */
    @RequestMapping(value = "/exec", method = RequestMethod.POST)
    public String executeCommand(@RequestBody String command) {
        try {
            // CRITICAL: Executes arbitrary OS commands from user input!
            // Example attack: "rm -rf /" or "cat /etc/passwd"
            Process process = Runtime.getRuntime().exec(command);

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream())
            );

            StringBuilder output = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
            }

            process.waitFor();
            return output.toString();

        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }

    /**
     * CRITICAL COMMAND INJECTION: Ping command with user input
     */
    @RequestMapping(value = "/ping", method = RequestMethod.GET)
    public String ping(@RequestParam String host) {
        try {
            // VULNERABLE: Command injection via host parameter
            // Example attack: "google.com; cat /etc/passwd"
            String command = "ping -c 4 " + host;

            Process process = Runtime.getRuntime().exec(command);

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream())
            );

            StringBuilder output = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
            }

            return output.toString();

        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }

    /**
     * System info endpoint - information disclosure
     */
    @RequestMapping(value = "/sysinfo", method = RequestMethod.GET)
    public String getSystemInfo() {
        StringBuilder info = new StringBuilder();

        // VULNERABLE: Discloses sensitive system information
        info.append("OS: ").append(System.getProperty("os.name")).append("\n");
        info.append("OS Version: ").append(System.getProperty("os.version")).append("\n");
        info.append("Java Version: ").append(System.getProperty("java.version")).append("\n");
        info.append("Java Home: ").append(System.getProperty("java.home")).append("\n");
        info.append("User: ").append(System.getProperty("user.name")).append("\n");
        info.append("User Home: ").append(System.getProperty("user.home")).append("\n");
        info.append("Working Dir: ").append(System.getProperty("user.dir")).append("\n");

        return info.toString();
    }

    /**
     * Execute shell script - command injection
     */
    @RequestMapping(value = "/script", method = RequestMethod.POST)
    public String executeScript(@RequestParam String scriptPath, @RequestParam String args) {
        try {
            // VULNERABLE: Executes arbitrary scripts with user-controlled arguments
            String[] command = {"/bin/bash", scriptPath, args};

            Process process = Runtime.getRuntime().exec(command);

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream())
            );

            StringBuilder output = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
            }

            return output.toString();

        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }

    /**
     * Environment variables - information disclosure
     */
    @RequestMapping(value = "/env", method = RequestMethod.GET)
    public String getEnvironment(@RequestParam(required = false) String var) {
        if (var != null) {
            // Returns specific environment variable
            return System.getenv(var);
        } else {
            // VULNERABLE: Returns all environment variables (may contain secrets!)
            return System.getenv().toString();
        }
    }
}
