package io.github.tringh.akkatopics.wallets;

import akka.actor.typed.Behavior;
import akka.actor.typed.javadsl.*;

import java.time.Duration;

public class BlockableWallet extends AbstractBehavior<BlockableWallet.Command> {

    public sealed interface Command permits Increase, Deactivate, Activate {}

    record Increase(int amount) implements Command {}

    record Deactivate(int millis) implements Command {}

    private record Activate() implements Command {}

    public static Behavior<Command> create(int initTotal, int max) {
        return Behaviors.setup(context -> new BlockableWallet(context, initTotal, max));
    }

    private final int max;

    private int total;

    private BlockableWallet(ActorContext<Command> context, int initTotal, int max) {
        super(context);
        this.max = max;
        this.total = initTotal;
    }

    @Override
    public Receive<Command> createReceive() {
        return newReceiveBuilder().onMessage(Command.class, this::activated).build();
    }

    private Behavior<Command> activated(Command command) {
        return switch (command) {
            case Increase increase -> {
                var current = total + increase.amount;
                if (current > max) {
                    getContext().getLog().info(
                            "I'm overloaded. Counting {} while max is {}", current, max);
                    yield  Behaviors.stopped();
                }
                getContext().getLog().info("Increasing to {}.", current);
                total = current;
                yield Behaviors.receiveMessage(this::activated);
            }
            case Activate activate -> {
                yield  Behaviors.same();
            }
            case Deactivate deactivate -> {
                yield  Behaviors.withTimers(timer -> {
                    timer.startSingleTimer(new Activate(), Duration.ofMillis(deactivate.millis));
                    return Behaviors.receiveMessage(this::deactivated);
                });
            }
        };
    }

    private Behavior<Command> deactivated(Command command) {
        return switch (command) {
            case Increase increase -> {
                getContext().getLog().info("Wallet is deactivated. Can't increase.");
                yield  Behaviors.same();
            }
            case Activate activate -> {
                yield  Behaviors.receiveMessage(this::activated);
            }
            case Deactivate deactivate -> {
                yield  Behaviors.same();
            }
        };
    }
}
