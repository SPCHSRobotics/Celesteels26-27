package org.firstinspires.ftc.sandbox.henry;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;

/** Hold A for intake or B for reverse. Holding both stops the motor. */
public final class Intake {
    private static final double INTAKE_POWER = 0.70;
    public final DcMotor intakeMotor;

    public Intake(HardwareMap hardwareMap) {
        // Expansion Hub 2, motor port 2.
        intakeMotor = hardwareMap.get(DcMotor.class, "intakeMotor");
        intakeMotor.setDirection(DcMotorSimple.Direction.REVERSE);
        stop();
    }

    public void intakeTTfx(Gamepad gamepad, Telemetry telemetry) {
        boolean forward = gamepad.a;
        boolean reverse = gamepad.b;
        if (forward == reverse) {
            stop();
            telemetry.addData("Intake (A/B)", "Off");
        } else {
            intakeMotor.setPower(forward ? INTAKE_POWER : -INTAKE_POWER);
            telemetry.addData("Intake (A/B)", forward ? "Forward" : "Reverse");
        }
    }

    public void stop() {
        intakeMotor.setPower(0);
    }
}
