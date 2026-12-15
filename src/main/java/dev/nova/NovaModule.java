package dev.nova;
public final class NovaModule {
    public final String id, name, description, category, icon;
    public final boolean implemented;
    public NovaModule(String id, String name, String description, String category, String icon, boolean implemented) {
        this.id=id; this.name=name; this.description=description; this.category=category; this.icon=icon; this.implemented=implemented;
    }
}
