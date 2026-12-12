package org.firstinspires.ftc.sandbox.henry;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;

/** Robot-centric mecanum drive for the FTC Robotic profile in slot 1. */
public final class Drive {
    private static final double RIGHT_STICK_POWER = 0.55;
    private static final double MAX_TURN_POWER = 0.50;
    private static final float DEADZONE = 0.10f;
    private static final long CENTER_TIME_NS = 500_000_000L; // Half a second

    private int controllerId = Gamepad.ID_UNASSOCIATED;
    private long centeredSinceNs;
    private boolean centerConfirmed;

    public final DcMotor frontLeftDrive;
    public final DcMotor backLeftDrive;
    public final DcMotor frontRightDrive;
    public final DcMotor backRightDrive;

    public Drive(HardwareMap hardwareMap) {
        // Motor ports on the Control Hub in the active robot configuration.
        backLeftDrive = hardwareMap.get(DcMotor.class, "backLeftDrive");     // 0
        frontLeftDrive = hardwareMap.get(DcMotor.class, "frontLeftDrive");   // 1
        frontRightDrive = hardwareMap.get(DcMotor.class, "frontRightDrive"); // 2
        backRightDrive = hardwareMap.get(DcMotor.class, "backRightDrive");   // 3

        // The two sides are mirror-mounted. Positive power should roll every wheel forward.
        frontLeftDrive.setDirection(DcMotorSimple.Direction.REVERSE);
        backLeftDrive.setDirection(DcMotorSimple.Direction.REVERSE);
        frontRightDrive.setDirection(DcMotorSimple.Direction.FORWARD);
        backRightDrive.setDirection(DcMotorSimple.Direction.FORWARD);
        stop();
    }

    // Ignore small offsets and smoothly scale the remaining travel to full power.
    private static double filterStick(float value) {
        double magnitude = Math.abs(value);
        if (magnitude <= DEADZONE) {
            return 0.0;
        }
        return Math.copySign((magnitude - DEADZONE) / (1.0 - DEADZONE), value);
    }

    private static boolean assigned(int id) {
        return id != Gamepad.ID_UNASSOCIATED && id != Gamepad.ID_SYNTHETIC;
    }

    private static boolean leftCentered(float lx, float ly) {
        return Math.abs(lx) <= DEADZONE && Math.abs(ly) <= DEADZONE;
    }

    /** False keeps all mechanisms off until Gamepad 1 is ready, without ending TeleOp. */
    public boolean driveTTfx(Gamepad pad, Telemetry telemetry) {
        int id = pad.getGamepadId();
        float lx = pad.left_stick_x;
        float ly = pad.left_stick_y;
        boolean left = pad.dpad_left;
        boolean right = pad.dpad_right;
        boolean up = pad.dpad_up;
        boolean down = pad.dpad_down;
        // These bounds also reject NaN and infinite stick readings.
        boolean validAxes = Math.abs(lx) <= 1 && Math.abs(ly) <= 1;
        boolean conflictingButtons = (left && right) || (up && down);
        if (!assigned(id) || !validAxes || conflictingButtons) {
            stop();
            telemetry.addData("Drive", !assigned(id) ? "Assign Gamepad 1"
                    : conflictingButtons ? "Release the D-pad" : "Invalid left stick reading");
            return false;
        }
        if (id != controllerId) {
            stop();
            controllerId = id;
        }

        // After PLAY or a reconnect, wait for neutral before accepting any motor commands.
        if (!centerConfirmed) {
            if (!leftCentered(lx, ly) || left || right || up || down
                    || pad.a || pad.b || pad.x || pad.left_bumper) {
                centeredSinceNs = 0;
                telemetry.addData("Drive", "Release sticks, D-pad, paddles, A, B, X and LB");
                return false;
            }
            long now = System.nanoTime();
            if (centeredSinceNs == 0) {
                centeredSinceNs = now;
            }
            if (now - centeredSinceNs < CENTER_TIME_NS) {
                telemetry.addData("Drive", "Checking neutral (0.5 s)");
                return false;
            }
            centerConfirmed = true;
        }

        // The Elite profile sends D-pad buttons for the right stick. Ignore raw RX and RY.
        // Split power on diagonals and keep the original drivetrain's strafe sign.
        boolean diagonal = (up || down) && (left || right);
        double power = diagonal ? RIGHT_STICK_POWER / 2 : RIGHT_STICK_POWER;
        double forward = up ? power : down ? -power : 0;
        double lateral = left ? power : right ? -power : 0;

        // Left X rotates. Left Y retains variable forward/reverse without stacking power.
        double yaw = filterStick(lx) * MAX_TURN_POWER;
        double axial = filterStick(-ly);
        if (axial == 0) {
            axial = forward;
        } else if (axial * forward < 0) {
            axial = 0;
        }

        telemetry.addData("Drive", "Ready");
        telemetry.addData("Motion", "Forward %+.2f  Strafe L %+.2f  Turn R %+.2f", axial, lateral, yaw);
        driveMecanum(axial, lateral, yaw, telemetry);
        return true;
    }

    public void driveForward(double power, Telemetry telemetry) {
        driveMecanum(power, 0.0, 0.0, telemetry);
    }

    private void driveMecanum(double axial, double lateral, double yaw, Telemetry telemetry) {
        double frontLeft = axial + lateral + yaw;
        double frontRight = axial - lateral - yaw;
        double backLeft = axial - lateral + yaw;
        double backRight = axial + lateral - yaw;

        // Scale all four together only when a wheel would exceed full power.
        double max = Math.max(
                Math.max(Math.abs(frontLeft), Math.abs(frontRight)),
                Math.max(Math.abs(backLeft), Math.abs(backRight)));
        double scale = Math.max(1.0, max);

        frontLeft /= scale;
        frontRight /= scale;
        backLeft /= scale;
        backRight /= scale;

        frontLeftDrive.setPower(frontLeft);
        frontRightDrive.setPower(frontRight);
        backLeftDrive.setPower(backLeft);
        backRightDrive.setPower(backRight);

        telemetry.addData("Front L/R", "%.3f / %.3f", frontLeft, frontRight);
        telemetry.addData("Back L/R", "%.3f / %.3f", backLeft, backRight);
    }

    public void stop() {
        controllerId = Gamepad.ID_UNASSOCIATED;
        centerConfirmed = false;
        centeredSinceNs = 0;
        frontLeftDrive.setPower(0);
        frontRightDrive.setPower(0);
        backLeftDrive.setPower(0);
        backRightDrive.setPower(0);
    }
}
