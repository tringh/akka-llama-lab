package io.github.tringh.akkatopics.errorkernel;

import akka.actor.typed.ActorRef;
import akka.actor.typed.Behavior;
import akka.actor.typed.javadsl.AbstractBehavior;
import akka.actor.typed.javadsl.ActorContext;
import akka.actor.typed.javadsl.Behaviors;
import akka.actor.typed.javadsl.Receive;

import java.util.List;

public class Guardian extends AbstractBehavior<Guardian.Command> {

    public sealed interface Command permits BatchStart, StreamStart {}

    public record BatchStart(List<String> texts) implements Command {}

    public record StreamStart(int streamId, List<String> texts) implements Command {}

    public static Behavior<Command> create() {
        return Behaviors.setup(Guardian::new);
    }

    private final ActorRef<Manager.Command> manager;

    private Guardian(ActorContext<Command> context) {
        super(context);
        manager = context.spawn(Manager.create(), "manager");
    }

    @Override
    public Receive<Guardian.Command> createReceive() {
        return newReceiveBuilder().onMessage(BatchStart.class, this::onStartBatch)
                .onMessage(StreamStart.class, this::onStartStream).build();
    }

    private Behavior<Command> onStartBatch(BatchStart batchStart) {
        manager.tell(new Manager.DelegateBatch(batchStart.texts()));
        return this;
    }

    private Behavior<Command> onStartStream(StreamStart streamStart) {
        manager.tell(new Manager.DelegateStream(streamStart.streamId, streamStart.texts));
        return this;
    }
}
