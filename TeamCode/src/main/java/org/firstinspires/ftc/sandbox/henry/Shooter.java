package org.firstinspires.ftc.sandbox.henry;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;

/** Runs both scoring motors while X is held. */
public final class Shooter {
    private static final double POLLEN_POWER = 0.55;
    private static final double NECTAR_POWER = 0.60;

    private final DcMotor leftShooter;
    private final DcMotor rightShooter;
    private boolean nectarMode = false;

    public Shooter(HardwareMap hardwareMap) {
        // Motor ports on Expansion Hub 2.
        leftShooter = hardwareMap.get(DcMotor.class, "leftShooter");   // 0
        rightShooter = hardwareMap.get(DcMotor.class, "rightShooter"); // 1
        leftShooter.setDirection(DcMotorSimple.Direction.REVERSE);
        rightShooter.setDirection(DcMotorSimple.Direction.FORWARD);
        stop();
    }

    public void shooterTTfx(Gamepad gamepad, Telemetry telemetry) {
        // Each press of LB changes the mode once, even if held down.
        if (gamepad.leftBumperWasPressed()) {
            nectarMode = !nectarMode;
        }

        double selectedPower = nectarMode ? NECTAR_POWER : POLLEN_POWER;
        boolean running = gamepad.x;
        setPower(running ? selectedPower : 0.0);

        telemetry.addData("Mode (LB)", "%s (%.0f%%)",
                nectarMode ? "Nectar" : "Pollen", selectedPower * 100);
        telemetry.addData("Shooter (X)", running ? "Running" : "Off");
    }

    private void setPower(double power) {
        leftShooter.setPower(power);
        rightShooter.setPower(power);
    }

    public void stop() {
        setPower(0);
    }
}
