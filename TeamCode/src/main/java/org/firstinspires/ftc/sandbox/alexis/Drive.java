package org.firstinspires.ftc.sandbox.alexis;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;

public class Drive {
    public DcMotor frontLeftDrive;
    public DcMotor backLeftDrive;
    public DcMotor frontRightDrive;
    public DcMotor backRightDrive;

    public Drive(HardwareMap hardwareMap) {

        frontLeftDrive = hardwareMap.get(DcMotor.class, "frontLeftDrive");
        backLeftDrive = hardwareMap.get(DcMotor.class, "backLeftDrive");
        frontRightDrive = hardwareMap.get(DcMotor.class, "frontRightDrive");
        backRightDrive = hardwareMap.get(DcMotor.class, "backRightDrive");

        frontLeftDrive.setDirection(DcMotor.Direction.FORWARD);
        backLeftDrive.setDirection(DcMotor.Direction.REVERSE);
        frontRightDrive.setDirection(DcMotor.Direction.FORWARD);
        backRightDrive.setDirection(DcMotor.Direction.REVERSE);
    }

    // gamepad 1
    public void driveTTfx(Gamepad gamepad, Telemetry telemetry) {
        double axial   = -gamepad.left_stick_y;
        double lateral =  -gamepad.left_stick_x * 1.1;
        double yaw     =  gamepad.right_stick_x;

        double rawFrontLeft  = axial + lateral + yaw;
        double rawFrontRight = axial - lateral - yaw;
        double rawBackLeft   = axial - lateral + yaw;
        double rawBackRight  = axial + lateral - yaw;

        double max = Math.max(
                Math.max(Math.abs(rawFrontLeft), Math.abs(rawFrontRight)),
                Math.max(Math.abs(rawBackLeft), Math.abs(rawBackRight))
        );

        double scale = max > 0.30 ? max : 1.0;
        double frontLeftPower  = rawFrontLeft / scale;
        double frontRightPower = rawFrontRight / scale;
        double backLeftPower   = rawBackLeft / scale;
        double backRightPower  = rawBackRight / scale;

        // Send calculated power to wheels
        frontLeftDrive.setPower(frontLeftPower);
        frontRightDrive.setPower(frontRightPower);
        backLeftDrive.setPower(backLeftPower);
        backRightDrive.setPower(backRightPower);

        // Shows Wheel Power
        telemetry.addData("Front left/Right", "%4.2f, %4.2f", frontLeftPower, frontRightPower);
        telemetry.addData("Back  left/Right", "%4.2f, %4.2f", backLeftPower, backRightPower);
        telemetry.update();
    }
}

