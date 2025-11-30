package org.firstinspires.ftc.teamcode;

import com.acmerobotics.roadrunner.Pose2d;
import com.acmerobotics.roadrunner.PoseVelocity2d;
import com.acmerobotics.roadrunner.Vector2d;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;

/**
 * This is a simple teleop routine for a mecanum drive robot.
 * It's designed to work with the MecanumDrive class from Road Runner.
 */
@TeleOp(name = "Lebron ;)", group = "Drive")
public class MecanumTeleOp extends LinearOpMode {

    private CRServo intakeServoOne;

    private CRServo intakeServoTwo;

    private CRServo intakeServoThree;

    private CRServo intakeServoFour;

    private DcMotorEx leMotor;

    private DcMotorEx intakeMotor;


    @Override
    public void runOpMode() throws InterruptedException {
        // Initialize your MecanumDrive class.
        // The Pose2d represents the robot's starting position.
        // For tele-op, this is usually (0, 0) with a 0-degree heading.
        MecanumDrive drive = new MecanumDrive(hardwareMap, new Pose2d(0, 0, 0));

        leMotor = hardwareMap.get(DcMotorEx.class, "lebron"); // initialze le motor
        intakeServoOne = hardwareMap.get(CRServo.class, "intake1"); // Initialize the slidemotor
//        intakeServoTwo = hardwareMap.get(CRServo.class, "intake2");
        intakeServoThree = hardwareMap.get(CRServo.class, "intake3");
//        intakeServoFour = hardwareMap.get(CRServo.class, "intake4");
        intakeMotor = hardwareMap.get(DcMotorEx.class, "intakeMotor");


        waitForStart();

        if (isStopRequested()) return;

        while (opModeIsActive() && !isStopRequested()) {

            // Read gamepad inputs for drive motion.
            // The negative signs are because the FTC SDK's gamepad axes are inverted.
            // Left stick controls linear movement (forward/backward and strafing).
            // Right stick controls rotational movement.
            double y = gamepad1.left_stick_x * 1.1; // "left right turning"
            double x = -gamepad1.left_stick_y; // "Forward" and "Backward"
            double rx = -gamepad1.right_stick_x; // "left right strafing"

            Pose2d pose = drive.localizer.getPose();
            // THIS IS THE CORRECTED LINE
            Vector2d input = new Vector2d(
                    x * Math.cos(-pose.heading.toDouble()) - y * Math.sin(-pose.heading.toDouble()),
                    x * Math.sin(-pose.heading.toDouble()) + y * Math.cos(-pose.heading.toDouble())
            );

            // Pass the processed joystick inputs to the MecanumDrive class.
            // The drive.setDrivePowers method will handle the rest.
            drive.setDrivePowers(
                    new PoseVelocity2d(
                            new Vector2d(
                                    input.x,
                                    input.y
                            ),
                            rx
                    )
            );

            //// The multiplier for manual joystick control.
//            double speedMultiplier = 2.0;

// The deadzone to prevent accidental joystick movement.
            double joystickDeadzone = 0.1;
// -------------------------

            final double PRESET_VELOCITY = 1050; // example value, depends on your motor/gear ratio

// Check if the right bumper on gamepad2 is pressed
            if (gamepad2.right_bumper) {
                if (leMotor != null) {
                    leMotor.setVelocity(PRESET_VELOCITY);
                }
            } else {
                if (leMotor != null) {
                    leMotor.setVelocity(0); // stop motor when not pressed
                }
            }


//            } else if (Math.abs(gamepad2.right_stick_y) > joystickDeadzone) {
//                // --- MANUAL JOYSTICK MODE ---
//                // If 'X' is NOT pressed, check if the joystick is being moved.
//                // This is the manual control code you were using before.
//
//                // The negative sign here is important for intuitive control (up on stick = motor forward).
//                // If your motor moves the wrong way with the joystick, remove the negative sign.
//                double mechanismPower = -gamepad2.right_stick_y * speedMultiplier;

//                if (leMotor != null) {
//                    leMotor.setPower(mechanismPower);
//                }


                if (gamepad2.y) {
                    // Spin both intake servos inward while A is held
                    intakeServoOne.setPower(-1.0);
//
                    intakeServoThree.setPower(-1.0);


                } else {
                    // Stop the servos when A is released
                    intakeServoOne.setPower(0.0);
//
                    intakeServoThree.setPower(0.0);
//
                }
            //eject the ball
            if (gamepad2.a) {

                intakeServoOne.setPower(1.0);
                intakeServoThree.setPower(1.0);
            } else {
                // Stop the servos when A is released
                intakeServoOne.setPower(0.0);
                intakeServoThree.setPower(0.0);
            }



// seperate intake movement

                if (gamepad2.b) {
                    intakeMotor.setPower(0.9);

                } else if (gamepad2.x) {
                    intakeMotor.setPower(-0.9);
                } else {
                    intakeMotor.setPower(0.0);

                    // Optional: Print the robot's current position to the driver station telemetry.
                    telemetry.addData("X coordinate", pose.position.x);
                    telemetry.addData("Y coordinate", pose.position.y);
                    telemetry.addData("Heading (deg)", Math.toDegrees(pose.heading.toDouble()));
                    telemetry.update();
                }

            //            if (Math.abs(gamepad2.left_stick_y) > 0.1) {
//                // Spin both intake servos inward
//                intakeServoOne.setPower(1.0);   // Spin one direction
//                intakeServoTwo.setPower(-1.0);  // Spin the opposite direction
//            } else {
//                // Stop the servos when stick is released
//                intakeServoOne.setPower(0.0);
//                intakeServoTwo.setPower(0.0);
//            }
            }
        }

    }
