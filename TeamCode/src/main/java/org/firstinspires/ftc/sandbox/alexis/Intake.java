package org.firstinspires.ftc.sandbox.alexis;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;

public class Intake {
    public DcMotor intakeMotor;
    public Intake(HardwareMap hardwareMap) {

        intakeMotor = hardwareMap.get(DcMotor.class, "intakeMotor");
        intakeMotor.setDirection(DcMotorSimple.Direction.REVERSE);

    }
    // Gamepad 2
    public void intakeTTfx(Gamepad gamepad, Telemetry telemetry) {

        if (gamepad.b) {
            intakeMotor.setPower(0.7);
            telemetry.addData("Intake Status", "Forward");
        } else {
            intakeMotor.setPower(0);
            telemetry.addData("Intake Status", "Off");
        }

    }
}



