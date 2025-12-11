package io.github.tringh.akkatopics.errorkernel;

import akka.actor.typed.ActorRef;
import akka.actor.typed.Behavior;
import akka.actor.typed.javadsl.AbstractBehavior;
import akka.actor.typed.javadsl.ActorContext;
import akka.actor.typed.javadsl.Behaviors;
import akka.actor.typed.javadsl.Receive;

import java.time.Duration;
import java.util.List;

public class Manager extends AbstractBehavior<Manager.Command> {

    public sealed interface Command permits DelegateBatch, Report, DelegateStream, StreamReport {}

    public record DelegateBatch(List<String> texts) implements Command {}

    public record Report(String outline) implements Command {}

    public record DelegateStream(int streamId, List<String> texts) implements Command {}

    public record StreamReport(StreamWorker.Response response) implements Command {}

    private static final int TIMEOUT = 2;

    public static Behavior<Command> create() {
        return Behaviors.setup(Manager::new);
    }

    private ActorRef<StreamWorker.Response> streamResponseAdapter;

    private Manager(ActorContext<Command> context) {
        super(context);
    }

    @Override
    public Receive<Command> createReceive() {
        return newReceiveBuilder().onMessage(DelegateBatch.class, this::onDelegateBatch)
                .onMessage(Report.class, this::onReport)
                .onMessage(DelegateStream.class, this::onDelegateStream)
                .onMessage(StreamReport.class, this::onStreamReport)
                .build();
    }

    private Behavior<Command> onReport(Report report) {
        getContext().getLog().info(report.outline());
        return this;
    }

    private Behavior<Command> onDelegateBatch(DelegateBatch batchCmd) {
        batchCmd.texts().forEach(this::processText);
        return this;
    }

    private Behavior<Command> onDelegateStream(DelegateStream streamCmd) {
        var worker = getContext().spawn(StreamWorker.create(), "stream-worker");
        var streamResponseAdapter = getContext().messageAdapter(StreamWorker.Response.class, StreamReport::new);
        worker.tell(new StreamWorker.ParseStream(
                streamCmd.streamId(), streamCmd.texts(), streamResponseAdapter));
        return this;
    }

    private Behavior<Command> onStreamReport(StreamReport report) {
        var response = (StreamWorker.StreamResponse) report.response();
        getContext().getLog().info("Stream {} done for [{}]", response.streamId(), response.text());
        if (response.eos()) {
            getContext().getLog().info("Stream {} done all.", response.streamId());
        }
        return this;
    }

    private void processText(String text) {
        var worker = getContext().spawn(Worker.create(),
                String.format("worker-%s", text));
        getContext().ask(
                Worker.Response.class,
                worker,
                Duration.ofSeconds(TIMEOUT),
                replyTo -> new Worker.Parse(text, replyTo),
                (response, failure) -> {
                    if (response != null) {
                        return new Report(String.format("%s read by %s", text, worker.path().name()));
                    }
                    else {
                        return new Report(String.format("Reading %s has failed with [%s]", text, failure.getMessage()));
                    }
                }
        );
    }
}
