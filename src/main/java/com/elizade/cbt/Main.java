package com.elizade.cbt;

import com.elizade.cbt.dao.AttendanceDAO;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class Main {
    public static void main(String[] args) {
        SpringApplication.run(Main.class, args);
        System.out.println("\nElizade CBT Attendance System is running!");
        System.out.println("API available at: http://localhost:8080");
        System.out.println("Open the React frontend to start using the system.\n");
    }

    // Runs once, right after the app context loads and before it starts
    // serving requests. Resets every exam's attendance back to Absent so
    // every fresh launch begins from a clean slate.
    @Bean
    public CommandLineRunner resetAttendanceOnStartup(AttendanceDAO attendanceDAO) {
        return args -> {
            int updated = attendanceDAO.resetAllToAbsent();
            System.out.println("Startup reset: " + updated + " attendance rows set back to Absent.");
        };
    }
}
