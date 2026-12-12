package org.firstinspires.ftc.sandbox.henry;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

@Autonomous(name = "Henry - Forward Auto", group = "Henry")
public class ForwardAuto extends LinearOpMode {
    private static final double DRIVE_POWER = 0.30;
    private static final long DRIVE_TIME_MS = 1000;

    @Override
    public void runOpMode() {
        Drive drive = new Drive(hardwareMap);
        try {
            telemetry.addData("Ready", "Forward at %.0f%% for %d ms", DRIVE_POWER * 100, DRIVE_TIME_MS);
            telemetry.update();
            waitForStart();
            if (!opModeIsActive()) {
                return;
            }

            drive.driveForward(DRIVE_POWER, telemetry);
            telemetry.update();
            sleep(DRIVE_TIME_MS);
        } finally {
            drive.stop();
        }
    }
}
