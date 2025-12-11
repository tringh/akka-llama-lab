package io.github.tringh.akkatopics.errorkernel;

import akka.actor.typed.ActorRef;
import akka.actor.typed.Behavior;
import akka.actor.typed.javadsl.AbstractBehavior;
import akka.actor.typed.javadsl.ActorContext;
import akka.actor.typed.javadsl.Behaviors;
import akka.actor.typed.javadsl.Receive;

import java.security.SecureRandom;
import java.util.List;

public class StreamWorker extends AbstractBehavior<StreamWorker.Command> {

    public sealed interface Command permits ParseStream {}
    public record ParseStream(int streamId, List<String> texts, ActorRef<Response> replyTo) implements Command {}

    public sealed interface Response permits StreamResponse {}
    public record StreamResponse(int streamId, String text, boolean eos) implements Response {}

    private static final SecureRandom random = new SecureRandom();

    public static Behavior<Command> create() {
        return Behaviors.setup(StreamWorker::new);
    }

    private StreamWorker(ActorContext<Command> context) {
        super(context);
    }

    @Override
    public Receive<Command> createReceive() {
        return newReceiveBuilder().onMessage(ParseStream.class, this::onParseStream).build();
    }

    private Behavior<Command> onParseStream(ParseStream parseStream) {
        for (var text : parseStream.texts()) {
            fakeProcessStreamElem(text);
            getContext().getLog().info("Parsed [{}] of stream {} ", text, parseStream.streamId());
            parseStream.replyTo().tell(new StreamResponse(parseStream.streamId, text,
                    text == parseStream.texts().getLast()));
        }
        return this;
    }

    private void fakeProcessStreamElem(String text) {
        var endTime = System.currentTimeMillis() + random.nextInt(500, 1000);
        while (endTime > System.currentTimeMillis());
    }


}
