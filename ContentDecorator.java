// ContentDecorator.java
// Abstract Decorator — Decorator Pattern
public abstract class ContentDecorator implements Content {
    protected Content wrappedContent;

    public ContentDecorator(Content content) {
        this.wrappedContent = content;
    }

    @Override public String getTitle() { return wrappedContent.getTitle(); }
    @Override public String getType()  { return wrappedContent.getType(); }
    @Override public String getMeta()  { return wrappedContent.getMeta(); }
}
