package me.omaromar93.akcallersstudioapp.Utilities;

import javafx.animation.*;
import javafx.scene.Node;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.effect.Glow;
import javafx.util.Duration;
import me.omaromar93.akcallersstudioapp.Utilities.Data.Data;
import me.omaromar93.akcallersstudioapp.Utilities.Data.DataManager;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class AnimationManager {

    public static AnimationManager INSTANCE;

    private final Map<EasingType, Interpolator> interpolators;

    private static final Data settings = DataManager.INSTANCE.getorCreate("settings");

    public AnimationManager() {
        INSTANCE = this;
        interpolators = new HashMap<>();
        interpolators.put(EasingType.LINEAR, Interpolator.LINEAR);
        interpolators.put(EasingType.SINE_IN, new SineInInterpolator());
        interpolators.put(EasingType.SINE_OUT, new SineOutInterpolator());
        interpolators.put(EasingType.BACK_IN, new BackInInterpolator());
        interpolators.put(EasingType.BACK_OUT, new BackOutInterpolator());
        interpolators.put(EasingType.QUAD_IN, new QuadInInterpolator());
        interpolators.put(EasingType.QUART_IN, new QuartInInterpolator());
        interpolators.put(EasingType.QUART_OUT, new QuartOutInterpolator());
        interpolators.put(EasingType.QUINT_IN, new QuintInInterpolator());
        interpolators.put(EasingType.QUINT_OUT, new QuintOutInterpolator());
        interpolators.put(EasingType.BOUNCE_OUT, new BounceOutInterpolator());
        interpolators.put(EasingType.ELASTIC_OUT, new ElasticOutInterpolator());
        interpolators.put(EasingType.EXPONENTIAL_IN, new ExponentialInInterpolator());
        interpolators.put(EasingType.EXPONENTIAL_OUT, new ExponentialOutInterpolator());
    }

    public enum EasingType {
        LINEAR, SINE_IN, SINE_OUT, BACK_IN, BACK_OUT, QUAD_IN, QUART_IN, QUART_OUT, QUINT_IN, QUINT_OUT, BOUNCE_OUT, ELASTIC_OUT, EXPONENTIAL_IN, EXPONENTIAL_OUT
    }

    public void playToNode(final List<String> animations, final List<EasingType> easingTypes, final List<Float> fromValues, final List<Float> toValues, final Node node, final double duration, final double delay, final Runnable onFinished) {

        if (settings.get("animations").equals("on")) {
            final ParallelTransition parallelTransition = new ParallelTransition();
            parallelTransition.setDelay(Duration.seconds(delay));

            final int size = animations.size();
            for (int i = 0; i < size; i++) {
                final String animation = animations.get(i);
                final EasingType easingType = easingTypes.get(Math.min(i, easingTypes.size() - 1));
                final float fromValue = fromValues.get(i), toValue = toValues.get(i);
                final Interpolator interpolator = getInterpolator(easingType);

                resetNodeProperties(node, animation);

                KeyValue keyValue = null;
                switch (animation) {
                    case "fade" -> {
                        node.setOpacity(fromValue);
                        keyValue = new KeyValue(node.opacityProperty(), toValue, interpolator);
                    }
                    case "blur" -> {
                        final GaussianBlur gaussianBlur = new GaussianBlur(fromValue);
                        node.setEffect(gaussianBlur);
                        keyValue = new KeyValue(gaussianBlur.radiusProperty(), toValue, interpolator);
                    }
                    case "glow" -> {
                        final Glow glow = new Glow(fromValue);
                        node.setEffect(glow);
                        keyValue = new KeyValue(glow.levelProperty(), toValue, interpolator);
                    }
                    case "rotate" -> {
                        node.setRotate(fromValue);
                        keyValue = new KeyValue(node.rotateProperty(), toValue, interpolator);
                    }
                    case "scaleX" -> {
                        node.setScaleX(fromValue);
                        keyValue = new KeyValue(node.scaleXProperty(), toValue, interpolator);
                    }
                    case "scaleY" -> {
                        node.setScaleY(fromValue);
                        keyValue = new KeyValue(node.scaleYProperty(), toValue, interpolator);
                    }
                    case "moveX" -> {
                        node.setTranslateX(fromValue);
                        keyValue = new KeyValue(node.translateXProperty(), toValue, interpolator);
                    }
                    case "moveY" -> {
                        node.setTranslateY(fromValue);
                        keyValue = new KeyValue(node.translateYProperty(), toValue, interpolator);
                    }
                }

                if (keyValue != null) {
                    KeyFrame keyFrame = new KeyFrame(Duration.seconds(duration), keyValue);
                    final Timeline timeline = new Timeline(keyFrame);
                    parallelTransition.getChildren().add(timeline);
                }
            }

            parallelTransition.setOnFinished(event -> {
                if (onFinished != null) {
                    onFinished.run();
                }
            });
            parallelTransition.play();
            return;
        }
        if (onFinished != null) {
            onFinished.run();
        }
    }

    private void resetNodeProperties(final Node node, final String animation) {
        switch (animation) {
            case "fade" -> node.setOpacity(1.0);
            case "blur", "glow" -> node.setEffect(null);
            case "rotate" -> node.setRotate(0);
            case "scaleX" -> node.setScaleX(1.0);
            case "scaleY" -> node.setScaleY(1.0);
            case "moveX" -> node.setTranslateX(0.0);
            case "moveY" -> node.setTranslateY(0.0);
        }
    }

    private Interpolator getInterpolator(final EasingType easingType) {
        return interpolators.get(easingType);
    }

    // Custom Interpolators

    private static final class SineInInterpolator extends Interpolator {
        @Override
        protected double curve(final double t) {
            return 1 - Math.cos((t * Math.PI) / 2);
        }
    }

    private static final class SineOutInterpolator extends Interpolator {
        @Override
        protected double curve(final double t) {
            return Math.sin((t * Math.PI) / 2);
        }
    }

    private static final class BackInInterpolator extends Interpolator {
        @Override
        protected double curve(final double t) {
            final double s = 1.70158;
            return t * t * ((s + 1) * t - s);
        }
    }

    private static final class BackOutInterpolator extends Interpolator {
        @Override
        protected double curve(final double t) {
            final double s = 1.70158;
            final double t1 = t - 1;
            return (t1 * t1 * ((s + 1) * t1 + s) + 1);
        }
    }

    private static final class QuadInInterpolator extends Interpolator {
        @Override
        protected double curve(final double t) {
            return t * (2 - t);
        }
    }

    private static final class QuartInInterpolator extends Interpolator {
        @Override
        protected double curve(final double t) {
            return t * t * t * t;
        }
    }

    private static final class QuartOutInterpolator extends Interpolator {
        @Override
        protected double curve(final double t) {
            final double t1 = t - 1;
            return 1 - t1 * t1 * t1 * t1;
        }
    }

    private static final class QuintInInterpolator extends Interpolator {
        @Override
        protected double curve(final double t) {
            return t * t * t * t * t;
        }
    }

    private static final class QuintOutInterpolator extends Interpolator {
        @Override
        protected double curve(final double t) {
            final double t1 = t - 1;
            return t1 * t1 * t1 * t1 * t1 + 1;
        }
    }

    private static final class BounceOutInterpolator extends Interpolator {
        @Override
        protected double curve(final double t) {
            if (t < 1 / 2.75) {
                return 7.5625 * t * t;
            } else if (t < 2 / 2.75) {
                final double t1 = t - 1.5 / 2.75;
                return 7.5625 * t1 * t1 + 0.75;
            } else if (t < 2.5 / 2.75) {
                final double t1 = t - 2.25 / 2.75;
                return 7.5625 * t1 * t1 + 0.9375;
            } else {
                final double t1 = t - 2.625 / 2.75;
                return 7.5625 * t1 * t1 + 0.984375;
            }
        }
    }

    private static final class ElasticOutInterpolator extends Interpolator {
        @Override
        protected double curve(final double t) {
            if (t == 0) return 0;
            if (t == 1) return 1;
            return Math.pow(2, -10 * t) * Math.sin((t - 0.075) * (2 * Math.PI) / 0.3) + 1;
        }
    }

    private static final class ExponentialInInterpolator extends Interpolator {
        @Override
        protected double curve(final double t) {
            return t == 0 ? 0 : Math.pow(2, 10 * (t - 1));
        }
    }

    private static final class ExponentialOutInterpolator extends Interpolator {
        @Override
        protected double curve(final double t) {
            return t == 1 ? 1 : 1 - Math.pow(2, -10 * t);
        }
    }
}