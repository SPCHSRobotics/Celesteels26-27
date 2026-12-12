package org.firstinspires.ftc.sandbox.henry;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.ElapsedTime;

/** Single-driver TeleOp using Gamepad 1 for all three subsystems. */
@TeleOp(name = "BidaBoda", group = "Linear OpMode")
public class TeleOpMain extends LinearOpMode {
    @Override
    public void runOpMode() {
        Drive drive = new Drive(hardwareMap);
        Shooter shooter = new Shooter(hardwareMap);
        Intake intake = new Intake(hardwareMap);

        try {
            telemetry.addData("Status", "Initialized - press PLAY");
            telemetry.addData("Controls", "X shooter, A intake, B reverse, LB mode");
            telemetry.addData("Gamepad 1", "Keep controls released for 0.5 s after PLAY");
            telemetry.update();

            waitForStart();
            if (isStopRequested()) {
                return;
            }

            gamepad1.resetEdgeDetection();
            ElapsedTime runtime = new ElapsedTime();
            while (opModeIsActive()) {
                if (drive.driveTTfx(gamepad1, telemetry)) {
                    shooter.shooterTTfx(gamepad1, telemetry);
                    intake.intakeTTfx(gamepad1, telemetry);
                } else {
                    // Stay in PLAY while waiting for the controller to be ready.
                    shooter.stop();
                    intake.stop();
                }
                telemetry.addData("Runtime", "%.1f s", runtime.seconds());
                telemetry.update();
            }
        } finally {
            drive.stop();
            shooter.stop();
            intake.stop();
        }
    }
}
