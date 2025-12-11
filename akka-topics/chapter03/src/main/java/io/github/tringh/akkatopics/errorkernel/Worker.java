package io.github.tringh.akkatopics.errorkernel;

import akka.actor.typed.ActorRef;
import akka.actor.typed.Behavior;
import akka.actor.typed.javadsl.AbstractBehavior;
import akka.actor.typed.javadsl.ActorContext;
import akka.actor.typed.javadsl.Behaviors;
import akka.actor.typed.javadsl.Receive;

import java.security.SecureRandom;

public class Worker extends AbstractBehavior<Worker.Command> {

    public sealed interface Command permits Parse {}
    public record Parse(String text, ActorRef<Response> replyTo) implements Command {}

    public sealed interface Response permits Done {}
    public record Done() implements Response {}

    public static Behavior<Command> create() {
        return Behaviors.setup(Worker::new);
    }

    private static final SecureRandom random = new SecureRandom();

    private Worker(ActorContext<Command> context) {
        super(context);
    }

    @Override
    public Receive<Command> createReceive() {
        return newReceiveBuilder().onMessage(Parse.class, this::onParse).build();
    }

    private Behavior<Command> onParse(Parse parse) {
        fakeLengthyParsing(parse.text);
        getContext().getLog().info("{}: done processing {}", getContext().getSelf().path().name(), parse.text);
        parse.replyTo().tell(new Done());
        return this;
    }

    private void fakeLengthyParsing(String text) {
        var endTime = System.currentTimeMillis() + random.nextInt(1000, 3000);
        while (endTime > System.currentTimeMillis());
    }
}
