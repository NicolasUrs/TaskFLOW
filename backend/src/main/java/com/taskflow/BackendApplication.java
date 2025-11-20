package com.taskflow;

import com.taskflow.service.AppointmentService;
import com.taskflow.service.UserService;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class BackendApplication {

    public static void main(String[] args) {

        ConfigurableApplicationContext ctx =
                SpringApplication.run(BackendApplication.class, args);

        UserService userService = ctx.getBean(UserService.class);
        AppointmentService appointmentService = ctx.getBean(AppointmentService.class);

        for (String arg : args) {
            System.out.println("Program argument: " + arg);

            if (arg.equalsIgnoreCase("--reload-users")) {
                userService.reloadfromFile();
            }

            if (arg.equalsIgnoreCase("--reload-appointments")) {
                appointmentService.reloadFromFile();
            }
        }
    }
}
