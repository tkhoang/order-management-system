package io.github.tkhoang.oms.bdd

import ch.qos.logback.classic.Logger
import ch.qos.logback.classic.spi.ILoggingEvent
import ch.qos.logback.core.AppenderBase
import ch.qos.logback.core.ConsoleAppender
import io.cucumber.java.After
import io.cucumber.java.Before
import org.slf4j.LoggerFactory
import java.util.concurrent.CopyOnWriteArrayList

/** Collects what the application prints during a scenario, formatted exactly as on the console. */
class CapturedLogs {
    private val printed = CopyOnWriteArrayList<String>()
    private val rootLogger = LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME) as Logger
    private val recorder =
        object : AppenderBase<ILoggingEvent>() {
            override fun append(event: ILoggingEvent) {
                printed += String(console().encoder.encode(event))
            }
        }

    /** One item per log entry: an error and its stack trace are a single entry. */
    val entries: List<String>
        get() = printed.toList()

    val lines: List<String>
        get() = printed.flatMap { it.trimEnd().lines() }

    @Before
    fun startRecording() {
        recorder.context = rootLogger.loggerContext
        recorder.start()
        rootLogger.addAppender(recorder)
    }

    @After
    fun stopRecording() {
        rootLogger.detachAppender(recorder)
    }

    private fun console() =
        rootLogger
            .iteratorForAppenders()
            .asSequence()
            .filterIsInstance<ConsoleAppender<ILoggingEvent>>()
            .first()
}
