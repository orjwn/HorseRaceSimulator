package com.example.simulation.controllers;

import com.example.simulation.models.Horse;
import javafx.geometry.VPos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

import java.util.List;

final class RaceTrackView {
    private static final int TRACK_TOP = 92;
    private static final int LANE_HEIGHT = 68;
    private static final int LANE_LABEL_WIDTH = 160;
    private static final int HORSE_NOSE = 91;
    private static final Color INK = Color.web("#29241f");
    private static final Color CREAM = Color.web("#fff4dd");
    private static final Font LABEL = Font.font("Segoe UI", FontWeight.BOLD, 12);
    private static final Font NAME = Font.font("Segoe UI", FontWeight.BOLD, 14);
    private static final Color[] COATS = {
            Color.web("#944d34"), Color.web("#5a3a2e"), Color.web("#af7249"), Color.web("#76645b")
    };

    private final Canvas canvas;
    private final GraphicsContext gc;

    RaceTrackView(Canvas canvas) {
        this.canvas = canvas;
        this.gc = canvas.getGraphicsContext2D();
    }

    static double heightFor(int horseCount) {
        return TRACK_TOP + Math.max(3, horseCount) * LANE_HEIGHT + 24;
    }

    void draw(List<Horse> horses, double raceDistance, double seconds, boolean racing, Horse winner) {
        double width = canvas.getWidth();
        if (width < 400) {
            return;
        }
        double start = LANE_LABEL_WIDTH + HORSE_NOSE + 16;
        double finish = width - 78;
        int laneCount = Math.max(3, horses.size());
        double trackBottom = TRACK_TOP + laneCount * LANE_HEIGHT;
        gc.setTextBaseline(VPos.CENTER);
        gc.setTextAlign(TextAlignment.LEFT);
        gc.setLineCap(StrokeLineCap.BUTT);
        drawInfield(width);

        for (int lane = 0; lane < laneCount; lane++) {
            double y = TRACK_TOP + lane * LANE_HEIGHT;
            drawLane(width, y, lane, lane < horses.size() ? horses.get(lane) : null, winner);
        }

        drawMarkers(start, finish, trackBottom);
        gc.setFill(Color.web("#416144"));
        gc.fillRect(0, trackBottom, width, 24);
        drawRail(0, width, trackBottom + 2);

        for (int lane = 0; lane < horses.size(); lane++) {
            Horse horse = horses.get(lane);
            double progress = Math.min(1, horse.getDistanceTravelled() / raceDistance);
            double nose = start + (finish - start) * progress;
            double y = TRACK_TOP + lane * LANE_HEIGHT;
            double phase = racing && !horse.isHasFallen() ? seconds * 16 + lane * 1.7 : 0;
            Color silk = Color.web(horse.getCoatColour());
            Color coat = switch (horse.getCoatColour()) {
                case "black" -> Color.web("#3d3330");
                case "brown" -> COATS[1];
                default -> COATS[lane % COATS.length];
            };
            drawHorse(nose - HORSE_NOSE, y + 4, coat, silk, phase, horse.isHasFallen(), horse == winner);
        }

        if (horses.isEmpty()) {
            gc.setFill(INK);
            gc.setFont(NAME);
            gc.setTextAlign(TextAlignment.CENTER);
            gc.fillText("No horses in the field", (start + finish) / 2, TRACK_TOP + 102);
            gc.setTextAlign(TextAlignment.LEFT);
        }
    }

    private void drawInfield(double width) {
        gc.setFill(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#aac4bb")), new Stop(1, Color.web("#e8dfaf"))));
        gc.fillRect(0, 0, width, TRACK_TOP);

        gc.setFill(Color.web("#859d70"));
        gc.beginPath();
        gc.moveTo(0, 31);
        gc.bezierCurveTo(width * .18, -1, width * .25, 63, width * .47, 28);
        gc.bezierCurveTo(width * .67, 1, width * .78, 47, width, 18);
        gc.lineTo(width, TRACK_TOP);
        gc.lineTo(0, TRACK_TOP);
        gc.closePath();
        gc.fill();

        gc.setFill(Color.web("#597e4e"));
        gc.beginPath();
        gc.moveTo(0, 55);
        gc.bezierCurveTo(width * .25, 27, width * .39, 78, width * .6, 49);
        gc.bezierCurveTo(width * .76, 25, width * .94, 52, width, 35);
        gc.lineTo(width, TRACK_TOP);
        gc.lineTo(0, TRACK_TOP);
        gc.closePath();
        gc.fill();

        gc.setFill(Color.web("#769459"));
        gc.fillRect(0, 66, width, 26);
        gc.setFill(Color.web("#6a8956"));
        for (int x = 0; x < width; x += 64) {
            gc.fillPolygon(new double[]{x, x + 31, x + 55, x + 16},
                    new double[]{66, 66, TRACK_TOP, TRACK_TOP}, 4);
        }
        drawRail(0, width, TRACK_TOP - 11);
    }

    private void drawRail(double left, double right, double y) {
        gc.setFill(Color.web("#453e2f", .32));
        gc.fillRect(left, y + 5, right - left, 4);
        gc.setFill(Color.web("#ede3c5"));
        gc.fillRect(left, y, right - left, 4);
        for (double x = left + 14; x < right - 8; x += 65) {
            gc.fillRect(x, y - 3, 3, 13);
        }
    }

    private void drawLane(double width, double y, int lane, Horse horse, Horse winner) {
        boolean won = horse != null && horse == winner;
        gc.setFill(won ? Color.web("#e7bc79") : Color.web(lane % 2 == 0 ? "#d5ad7e" : "#cda375"));
        gc.fillRect(0, y, width, LANE_HEIGHT);
        gc.setFill(Color.web("#775a36", .17));
        for (int x = LANE_LABEL_WIDTH + 10; x < width - 6; x += 12) {
            int speckle = (x * 29 + lane * 13) % 53;
            gc.fillRect(x, y + 7 + speckle, 2 + x % 4, 1);
        }
        gc.setStroke(Color.web("#f1d4a6"));
        gc.setLineWidth(1);
        gc.strokeLine(0, y + .5, width, y + .5);

        gc.setFill(Color.web(lane % 2 == 0 ? "#244535" : "#203e31"));
        gc.fillRect(0, y + 1, LANE_LABEL_WIDTH, LANE_HEIGHT - 1);
        if (horse == null) {
            return;
        }
        gc.setFill(won ? Color.web("#f5d790") : Color.web(horse.getCoatColour()).interpolate(CREAM, .52));
        gc.fillRoundRect(12, y + 20, 27, 27, 7, 7);
        gc.setFill(INK);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(LABEL);
        gc.fillText(Integer.toString(lane + 1), 25.5, y + 33);
        gc.setTextAlign(TextAlignment.LEFT);
        gc.setFill(CREAM);
        gc.setFont(NAME);
        gc.fillText(horse.getName(), 48, y + 24, LANE_LABEL_WIDTH - 57);
        gc.setFill(Color.web("#c3d3b8"));
        gc.setFont(LABEL);
        String description = won ? "Winner" : horse.isHasFallen() ? "Fell" : horse.getBreed();
        gc.fillText(description, 48, y + 44, LANE_LABEL_WIDTH - 57);
    }

    private void drawMarkers(double start, double finish, double bottom) {
        gc.setStroke(Color.web("#fff4dd", .8));
        gc.setLineWidth(2);
        gc.setLineDashes(5, 5);
        gc.strokeLine(start + 1, TRACK_TOP, start + 1, bottom);
        gc.setLineDashes();
        for (int row = 0; TRACK_TOP + row * 7 < bottom; row++) {
            for (int col = 0; col < 2; col++) {
                gc.setFill((row + col) % 2 == 0 ? CREAM : INK);
                double y = TRACK_TOP + row * 7;
                gc.fillRect(finish + col * 7, y, 7, Math.min(7, bottom - y));
            }
        }

        gc.setFont(LABEL);
        gc.setTextAlign(TextAlignment.CENTER);
        drawSign(start, "START");
        drawSign(finish + 7, "FINISH");
        gc.setTextAlign(TextAlignment.LEFT);
    }

    private void drawSign(double centre, String text) {
        gc.setFill(Color.web("#dfd2ae"));
        gc.fillRect(centre - 1.5, 63, 3, 19);
        gc.setFill(Color.web("#243c2e"));
        gc.fillRoundRect(centre - 30, 42, 60, 24, 6, 6);
        gc.setFill(CREAM);
        gc.fillText(text, centre, 54);
    }

    private void drawHorse(double x, double y, Color coat, Color silk, double phase, boolean fallen, boolean won) {
        gc.save();
        gc.translate(x, y);
        gc.setFill(Color.web("#4e3521", .25));
        gc.fillOval(9, 51, 78, 7);
        if (fallen) {
            gc.translate(7, 24);
            gc.scale(.86, .58);
        } else {
            gc.translate(0, Math.sin(phase * 2) * 2);
        }

        Color darkCoat = coat.deriveColor(0, 1, .65, 1);
        gc.setLineCap(StrokeLineCap.ROUND);
        drawLeg(29, 35, phase + Math.PI, darkCoat, false);
        drawLeg(65, 33, phase, darkCoat, true);

        gc.setStroke(darkCoat);
        gc.setLineWidth(4);
        gc.beginPath();
        gc.moveTo(25, 27);
        gc.bezierCurveTo(15, 26, 14, 37, 4, 37 + Math.sin(phase) * 4);
        gc.stroke();

        gc.setFill(darkCoat);
        gc.fillPolygon(new double[]{52, 63, 70, 75, 78, 60}, new double[]{31, 19, 12, 13, 22, 37}, 6);
        gc.setFill(coat);
        gc.fillOval(20, 22, 49, 22);
        gc.fillPolygon(new double[]{55, 64, 74, 79, 74, 70, 65, 57},
                new double[]{31, 24, 14, 20, 29, 37, 42, 42}, 8);
        gc.fillOval(70, 14, 14, 12);
        gc.fillRoundRect(78, 19, 13, 9, 6, 6);
        gc.fillPolygon(new double[]{73, 74, 78}, new double[]{18, 9, 16}, 3);
        gc.setFill(INK);
        gc.fillOval(78, 17, 2.5, 2.5);
        gc.fillOval(87, 22, 2, 2);

        drawLeg(31, 39, phase, coat, false);
        drawLeg(63, 37, phase + Math.PI, coat, true);

        gc.setFill(won ? Color.web("#ffec9e") : CREAM);
        gc.fillRoundRect(39, 23, 15, 13, 4, 4);
        gc.setFill(silk);
        gc.fillRoundRect(41, 24, 11, 10, 3, 3);
        gc.setStroke(INK);
        gc.setLineWidth(1);
        gc.strokeLine(63, 21, 86, 25);
        gc.setStroke(CREAM);
        gc.setLineWidth(4);
        gc.strokePolyline(new double[]{48, 53, 50}, new double[]{22, 28, 34}, 3);
        gc.setStroke(silk.deriveColor(0, .85, 1.15, 1));
        gc.setLineWidth(5);
        gc.strokePolyline(new double[]{51, 58, 65}, new double[]{13, 18, 21}, 3);
        gc.setFill(silk);
        gc.fillOval(42, 11, 16, 13);
        gc.setFill(Color.web("#dfaa7d"));
        gc.fillOval(56, 8, 8, 8);
        gc.setFill(silk);
        gc.fillOval(53, 4, 12, 8);
        gc.fillRoundRect(57, 9, 11, 2, 2, 2);
        gc.restore();
    }

    private void drawLeg(double x, double y, double phase, Color coat, boolean front) {
        double swing = Math.sin(phase);
        double lift = Math.max(0, Math.cos(phase)) * 8;
        double knee = x + (front ? 4 : -4) + swing * 7;
        double hoof = x + swing * 14;
        double hoofY = 55 - lift;
        gc.setStroke(coat);
        gc.setLineWidth(3.5);
        gc.strokePolyline(new double[]{x, knee, hoof}, new double[]{y, y + 8, hoofY}, 3);
        gc.setStroke(INK);
        gc.setLineWidth(2);
        gc.strokeLine(hoof - 1, hoofY, hoof + 2, hoofY);
    }
}
