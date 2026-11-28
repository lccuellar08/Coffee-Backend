import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.exposed.v1.jdbc.transactions.suspendTransaction

suspend fun <T> dbQuery(block: () -> T): T =
    withContext(Dispatchers.IO) { suspendTransaction { block() } }
