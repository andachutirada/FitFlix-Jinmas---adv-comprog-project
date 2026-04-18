// CalorieCounterDecorator.java
// Concrete Decorator — Decorator Pattern
public class CalorieCounterDecorator extends ContentDecorator {
    public CalorieCounterDecorator(Content content) { super(content); }

    @Override
    public String getDescription() {
        return wrappedContent.getDescription() + "\n   + Calorie Counter";
    }
}

// ─────────────────────────────────────────────────────

// WorkoutTimerDecorator.java
class WorkoutTimerDecorator extends ContentDecorator {
    public WorkoutTimerDecorator(Content content) { super(content); }

    @Override
    public String getDescription() {
        return wrappedContent.getDescription() + "\n   + Workout Timer";
    }
}

// ─────────────────────────────────────────────────────

// SubtitleDecorator.java
class SubtitleDecorator extends ContentDecorator {
    public SubtitleDecorator(Content content) { super(content); }

    @Override
    public String getDescription() {
        return wrappedContent.getDescription() + "\n   + Subtitles";
    }
}

// ─────────────────────────────────────────────────────

// HDDecorator.java
class HDDecorator extends ContentDecorator {
    public HDDecorator(Content content) { super(content); }

    @Override
    public String getDescription() {
        return wrappedContent.getDescription() + "\n   + HD Quality";
    }
}
