package net.villagerzock;

public class TestMain {
    public static void main(String[] args) {
        LaunchInjector injector = new LaunchInjector();
        injector.inject(args, (a)->0,"mods");
    }
}
