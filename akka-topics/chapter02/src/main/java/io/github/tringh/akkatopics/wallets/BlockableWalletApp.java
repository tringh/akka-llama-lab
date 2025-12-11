package io.github.tringh.akkatopics.wallets;

import akka.actor.typed.ActorSystem;

public class BlockableWalletApp {

    public static void main(String... args) {
        var initTotal = 0;
        var max = 5;
        var overload = 2;
        var system = ActorSystem.create(BlockableWallet.create(0, 5), "blockable-wallet");

        var increments = 0;
        var maybeDeactivated = false;
        while (increments < max - initTotal + overload) {
            system.tell(new BlockableWallet.Increase(1));
            if (!maybeDeactivated) {
                increments++;
                maybeDeactivated = true;
                system.tell(new BlockableWallet.Deactivate(150));
            }
            else {
                maybeDeactivated = false;
            }
            sleepMillis(100);
        }
    }

    private static void sleepMillis(int millis) {
        try {
            Thread.sleep(millis);
        }
        catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}
