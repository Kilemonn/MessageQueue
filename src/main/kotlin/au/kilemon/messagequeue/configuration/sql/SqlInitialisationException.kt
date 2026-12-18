package au.kilemon.messagequeue.configuration.sql

/**
 * A custom [RuntimeException] used to indicate that there was an error during the [au.kilemon.messagequeue.queue.sql.SqlMultiQueue] initialisation.
 *
 * @author github.com/Kilemonn
 */
class SqlInitialisationException(override val message: String, override val cause: Throwable? = null): RuntimeException(message, cause)
