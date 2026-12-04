package com.tharos.smsblocker

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.role.RoleManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Parcelable
import android.provider.ContactsContract
import android.provider.Telephony
import android.telephony.SmsManager
import android.util.Log
import android.util.Patterns
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MarkAsUnread
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Unarchive
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import com.tharos.smsblocker.ui.theme.SMSBlockerTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.parcelize.Parcelize
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

@Parcelize
data class Contact(
    val name: String,
    val number: String
) : Parcelable

@Parcelize
data class MessageThread(
    val threadId: String,
    val address: String,
    val contactName: String?,
    val snippet: String,
    val date: Long,
    val read: Boolean,
    val isSpam: Boolean = false,
    val isArchived: Boolean = false
) : Parcelable

@Parcelize
data class ChatMessage(
    val id: String,
    val body: String,
    val date: Long,
    val isMe: Boolean,
    val imageUri: Uri? = null,
    val isVideo: Boolean = false,
    val reactions: List<String> = emptyList()
) : Parcelable

@Parcelize
data class MmsData(val text: String, val imageUri: Uri?, val isVideo: Boolean = false) : Parcelable

enum class ActionType {
    DELETE, ARCHIVE, UNARCHIVE, BLOCK, UNBLOCK, MARK_READ, MARK_UNREAD
}

enum class ConversationView {
    MAIN, SPAM, ARCHIVE
}

data class ConversationAction(
    val type: ActionType,
    val label: String,
    val icon: ImageVector,
    val iconTint: Color = Color.Unspecified
)

private val messageCache = java.util.concurrent.ConcurrentHashMap<String, List<ChatMessage>>()
@Volatile private var lastSelfWriteTime = 0L

private val ALL_ACTIONS by lazy {
    mapOf(
        ActionType.DELETE to ConversationAction(ActionType.DELETE, "Delete", Icons.Default.Delete),
        ActionType.ARCHIVE to ConversationAction(ActionType.ARCHIVE, "Archive", Icons.Default.Archive),
        ActionType.UNARCHIVE to ConversationAction(ActionType.UNARCHIVE, "Unarchive", Icons.Default.Unarchive),
        ActionType.BLOCK to ConversationAction(ActionType.BLOCK, "Block & Report Spam", Icons.Default.Warning, Color.Red),
        ActionType.UNBLOCK to ConversationAction(ActionType.UNBLOCK, "Not Spam / Unblock", Icons.Default.Check),
        ActionType.MARK_READ to ConversationAction(ActionType.MARK_READ, "Mark as Read", Icons.Default.DoneAll),
        ActionType.MARK_UNREAD to ConversationAction(ActionType.MARK_UNREAD, "Mark as Unread", Icons.Default.MarkAsUnread)
    )
}

private val VIEW_ACTIONS = mapOf(
    ConversationView.SPAM to listOf(ActionType.MARK_READ, ActionType.MARK_UNREAD, ActionType.UNBLOCK, ActionType.ARCHIVE, ActionType.DELETE),
    ConversationView.ARCHIVE to listOf(ActionType.MARK_READ, ActionType.MARK_UNREAD, ActionType.UNARCHIVE, ActionType.BLOCK, ActionType.DELETE),
    ConversationView.MAIN to listOf(ActionType.MARK_READ, ActionType.MARK_UNREAD, ActionType.ARCHIVE, ActionType.BLOCK, ActionType.DELETE)
)

fun getConversationActions(view: ConversationView): List<ConversationAction> {
    return VIEW_ACTIONS[view]?.map { ALL_ACTIONS[it]!! } ?: emptyList()
}

class MainActivity : ComponentActivity() {
    private val initialAddress = mutableStateOf<String?>(null)
    private val openSpam = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        createNotificationChannel(this)
        
        initialAddress.value = intent.getStringExtra("address")
        openSpam.value = intent.getBooleanExtra("open_spam", false)

        setContent {
            SMSBlockerTheme {
                MainNavigation(
                    initialAddress = initialAddress.value,
                    shouldOpenSpam = openSpam.value
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        initialAddress.value = intent.getStringExtra("address")
        openSpam.value = intent.getBooleanExtra("open_spam", false)
    }
}

fun createNotificationChannel(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val notificationManager: NotificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val name = "SMS Messages"
        val descriptionText = "Notifications for new SMS messages"
        val importance = NotificationManager.IMPORTANCE_HIGH
        val channel = NotificationChannel("sms_channel", name, importance).apply {
            description = descriptionText
        }

        val spamName = "Spam Messages"
        val spamDescriptionText = "Silent notifications for blocked spam messages"
        val spamImportance = NotificationManager.IMPORTANCE_LOW
        val spamChannel = NotificationChannel("spam_channel", spamName, spamImportance).apply {
            description = spamDescriptionText
            setSound(null, null)
        }

        notificationManager.createNotificationChannel(channel)
        notificationManager.createNotificationChannel(spamChannel)
    }
}

@Composable
fun MainNavigation(initialAddress: String? = null, shouldOpenSpam: Boolean = false) {
    val context = LocalContext.current
    var currentScreen by rememberSaveable { mutableStateOf("threads") }
    var returnToScreen by rememberSaveable { mutableStateOf("threads") }
    var selectedThreadId by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedContactName by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedAddress by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedImageUri by rememberSaveable { mutableStateOf<Uri?>(null) }
    var selectedThreadIds by rememberSaveable { mutableStateOf(setOf<String>()) }

    LaunchedEffect(initialAddress, shouldOpenSpam) {
        if (shouldOpenSpam) {
            currentScreen = "spam"
        } else if (initialAddress != null) {
            selectedAddress = initialAddress
            selectedThreadId = null // Force reload by address
            currentScreen = "chat_by_address"
            clearNotificationMessages(context, initialAddress)
        }
    }
    
    val scope = rememberCoroutineScope()
    val hasRequiredPermissions = ContextCompat.checkSelfPermission(context, Manifest.permission.READ_SMS) == PackageManager.PERMISSION_GRANTED &&
                                ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED

    // Cache threads at the navigation level to avoid re-loading when returning from chat
    var threads by remember { mutableStateOf(loadThreadsFromCache(context)) }
    val deletionPrefs = remember { context.getSharedPreferences("pending_deletions", Context.MODE_PRIVATE) }
    var pendingDeletions by remember {
        mutableStateOf(deletionPrefs.getStringSet("ids", emptySet()) ?: emptySet()) 
    }
    var isLoading by rememberSaveable { mutableStateOf(hasRequiredPermissions && threads.isEmpty()) }
    var refreshTrigger by rememberSaveable { mutableIntStateOf(0) }

    val contactPrefs = remember { context.getSharedPreferences("contact_names", Context.MODE_PRIVATE) }
    val spamTimestampPrefs = remember { context.getSharedPreferences("spam_timestamps", Context.MODE_PRIVATE) }
    var contactCache by remember {
        mutableStateOf(contactPrefs.all.mapValues { it.value.toString() }) 
    }

    // Register a ContentObserver to listen for SMS and MMS database changes
    val observer = remember {
        object : android.database.ContentObserver(android.os.Handler(android.os.Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                Log.d("SMSBlocker", "SMS/MMS Database changed, triggering refresh")
                refreshTrigger++
            }
        }
    }

    DisposableEffect(Unit) {
        val cr = context.contentResolver
        cr.registerContentObserver(Telephony.Sms.CONTENT_URI, true, observer)
        cr.registerContentObserver(Telephony.Mms.CONTENT_URI, true, observer)
        cr.registerContentObserver("content://mms-sms/".toUri(), true, observer)
        onDispose {
            cr.unregisterContentObserver(observer)
        }
    }

    // Refresh threads whenever permissions or the database changes
    LaunchedEffect(hasRequiredPermissions, refreshTrigger) {
        if (hasRequiredPermissions) {
            if (threads.isEmpty()) isLoading = true

            withContext(Dispatchers.IO) {
                val keywords = getBlockerKeywords(context)
                val manualSpam = getManualSpam(context)
                val normalizedManualSpam = manualSpam.map { it.replace(Regex("[^0-9+]"), "") }
                    .filter { it.isNotEmpty() }
                    .toSet()
                val manualArchive = getManualArchive(context)
                val manualUnarchive = getManualUnarchive(context)
                val manualReadTimestamps = getManualReadTimestamps(context)
                val manualUnread = getManualUnread(context)
                val recordedSpam = spamTimestampPrefs.all.keys

                // Phase 0: Ultra-fast check for new messages
                val latestUpdates = fetchLatestThreadTimestamps(context)
                if (latestUpdates.isNotEmpty()) {
                    val hasNewer = latestUpdates.any { (tid, date) ->
                        val existing = threads.find { it.threadId == tid }
                        existing == null || date > existing.date + 1000
                    }
                    if (hasNewer) {
                        withContext(Dispatchers.Main) {
                            threads = threads.map { t ->
                                val newDate = latestUpdates[t.threadId]
                                if (newDate != null && newDate > t.date) t.copy(date = newDate, read = false) else t
                            }.sortedByDescending { it.date }
                        }
                    }
                }

                // Phase 1: Fast Fetch
                val baseThreads = fetchThreadsFast(context, contactCache)
                
                // Apply filtering logic
                val baseWithStatus = baseThreads.map { t ->
                    val isKeywordSpam = isSpamByKeyword(t.snippet, keywords)
                    val normalizedAddress = t.address.replace(Regex("[^0-9+]"), "")
                    val isManualSpam = manualSpam.contains(t.address) || 
                        (normalizedAddress.isNotEmpty() && normalizedAddress in normalizedManualSpam)
                    val isRecordedSpam = t.threadId in recordedSpam
                    val isForcedArchived = t.threadId in manualArchive
                    val isForcedUnarchived = t.threadId in manualUnarchive
                    val isForcedUnread = t.threadId in manualUnread
                    
                    val manualReadTime = manualReadTimestamps[t.threadId] ?: 0L
                    val isManualRead = manualReadTime > 0L && t.date <= manualReadTime + 1000L
                    val resolvedRead = if (isForcedUnread) false else (t.read || isManualRead)

                    // Trust manual list as override, then fallback to DB status
                    // Note: thread.isSpam from fetchThreadsFast is based on 'archived' or 'type'
                    // We will now treat 'archived' as ARCHIVED, and keywords/manual list/recorded spam as SPAM.
                    val resolvedArchived = if (isForcedArchived) true 
                                         else if (isForcedUnarchived) false 
                                         else t.isArchived

                    t.copy(
                        read = resolvedRead,
                        isSpam = t.isSpam || isKeywordSpam || isManualSpam || isRecordedSpam,
                        isArchived = resolvedArchived
                    )
                }
                
                val filteredBase = baseWithStatus.filter { it.threadId !in pendingDeletions }
                
                val mergedThreads = if (threads.isEmpty()) {
                    filteredBase
                } else {
                    val fetchedIds = filteredBase.map { it.threadId }.toSet()
                    val updatedFromFetched = filteredBase.map { new ->
                        val existing = threads.find { it.threadId == new.threadId }
                        if (existing != null) {
                            val isSameVersion = abs(new.date - existing.date) < 5000
                            val isForcedUnread = new.threadId in manualUnread
                            val resolvedRead = if (isForcedUnread) false else if (isSameVersion) (existing.read || new.read) else new.read
                            val maxDate = maxOf(new.date, existing.date)
                            new.copy(
                                date = maxDate,
                                read = resolvedRead,
                                snippet = new.snippet.ifBlank { existing.snippet },
                                contactName = new.contactName ?: existing.contactName,
                                isSpam = existing.isSpam || new.isSpam,
                                isArchived = if (isSameVersion) existing.isArchived else new.isArchived
                            )
                        } else {
                            new
                        }
                    }
                    val missingFromFetched = threads.filter { it.threadId !in fetchedIds && it.threadId !in pendingDeletions }
                    (updatedFromFetched + missingFromFetched).sortedByDescending { it.date }
                }

                withContext(Dispatchers.Main) {
                    threads = mergedThreads
                    isLoading = false
                }
                saveThreadsToCache(context, mergedThreads)
                
                // Phase 2: Background Deep Sync
                val updatedWithSnippets = resolveMissingSnippets(context, mergedThreads)
                val finalFiltered = updatedWithSnippets.filter { 
                    (it.snippet.isNotBlank() || it.date > 0) && it.threadId !in pendingDeletions 
                }
                
                val finalThreads = resolveThreadDetails(context, finalFiltered)
                
                val syncedThreads = finalThreads.map { updated ->
                    val existing = mergedThreads.find { it.threadId == updated.threadId }
                    val manualReadTime = manualReadTimestamps[updated.threadId] ?: 0L
                    val isManualRead = manualReadTime > 0L && updated.date <= manualReadTime + 1000L
                    val isForcedUnread = updated.threadId in manualUnread
                    if (existing != null && abs(updated.date - existing.date) < 5000) {
                        updated.copy(
                            read = if (isForcedUnread) false else (existing.read || updated.read || isManualRead),
                            isSpam = existing.isSpam || updated.isSpam,
                            isArchived = existing.isArchived
                        )
                    } else {
                        val isForcedArchived = updated.threadId in manualArchive
                        val isForcedUnarchived = updated.threadId in manualUnarchive
                        updated.copy(
                            read = if (isForcedUnread) false else (updated.read || isManualRead),
                            isSpam = updated.isSpam,
                            isArchived = if (isForcedArchived) true else if (isForcedUnarchived) false else updated.isArchived
                        )
                    }
                }

                val finalIds = syncedThreads.map { it.threadId }.toSet()
                val extraFromMerged = mergedThreads.filter { it.threadId !in finalIds && it.threadId !in pendingDeletions }
                val allSynced = (syncedThreads + extraFromMerged).sortedByDescending { it.date }

                withContext(Dispatchers.Main) {
                    threads = allSynced
                }

                // Track when threads enter spam and auto-delete after 7 days
                val now = System.currentTimeMillis()
                val sevenDaysAgo = now - (7 * 24 * 60 * 60 * 1000)
                spamTimestampPrefs.edit {
                    syncedThreads.forEach { thread ->
                        if (thread.isSpam) {
                            if (!spamTimestampPrefs.contains(thread.threadId)) putLong(thread.threadId, now)
                        } else {
                            remove(thread.threadId)
                        }
                    }
                }
                
                val timestamps = spamTimestampPrefs.all
                val toAutoDelete = syncedThreads.filter { thread ->
                    if (!thread.isSpam) return@filter false
                    val addedAt = (timestamps[thread.threadId] as? Long)
                        ?: (timestamps[thread.threadId] as? String)?.toLongOrNull()
                        ?: 0L
                    (addedAt in 1..<sevenDaysAgo) || (thread.date in 1..<sevenDaysAgo)
                }

                if (toAutoDelete.isNotEmpty()) {
                    val deletedIds = toAutoDelete.map { it.threadId }.toSet()
                    toAutoDelete.forEach { thread ->
                        deleteThread(context, thread.threadId, address = thread.address, isAutoDelete = true)
                    }
                    withContext(Dispatchers.Main) {
                        threads = threads.filter { it.threadId !in deletedIds }
                        saveThreadsToCache(context, threads)
                    }
                }
                
                // Cleanup pending deletions that are no longer returned by the provider
                val stillInProvider = baseThreads.map { it.threadId }.toSet()
                val newlyCleaned = pendingDeletions.intersect(stillInProvider)
                if (newlyCleaned != pendingDeletions) {
                    withContext(Dispatchers.Main) {
                        pendingDeletions = newlyCleaned
                    }
                    deletionPrefs.edit { putStringSet("ids", newlyCleaned) }
                }
                
                saveThreadsToCache(context, threads)
                contactCache = contactPrefs.all.mapValues { it.value.toString() }
            }
        }
    }

    val performDelete: (List<String>) -> Unit = { threadIds ->
        val updatedDeletions = pendingDeletions + threadIds
        pendingDeletions = updatedDeletions
        deletionPrefs.edit { putStringSet("ids", updatedDeletions) }
        scope.launch {
            threadIds.forEach { tid ->
                messageCache.remove(tid)
                val targetThread = threads.find { it.threadId == tid }
                deleteThread(context, tid, address = targetThread?.address, isAutoDelete = false)
            }
            threads = threads.filter { it.threadId !in threadIds }
            saveThreadsToCache(context, threads)
        }
    }

    val performBlock: (List<MessageThread>) -> Unit = { selectedThreads ->
        scope.launch {
            selectedThreads.forEach { thread ->
                blockNumber(context, thread.address, thread.snippet)
                markThreadAsSpam(context, thread.threadId, true)
            }
            val ids = selectedThreads.map { it.threadId }.toSet()
            threads = threads.map {
                if (it.threadId in ids) it.copy(isSpam = true, isArchived = false) else it
            }
            saveThreadsToCache(context, threads)
        }
    }

    val performUnblock: (List<MessageThread>) -> Unit = { selectedThreads ->
        scope.launch {
            selectedThreads.forEach { thread ->
                unblockNumber(context, thread.address)
                markThreadAsSpam(context, thread.threadId, false)
            }
            val ids = selectedThreads.map { it.threadId }.toSet()
            threads = threads.map {
                if (it.threadId in ids) it.copy(isSpam = false) else it
            }
            saveThreadsToCache(context, threads)
        }
    }

    val performArchive: (List<String>) -> Unit = { threadIds ->
        scope.launch {
            val currentArchived = getManualArchive(context)
            val currentUnarchived = getManualUnarchive(context)
            
            saveManualArchive(context, currentArchived + threadIds.toSet())
            saveManualUnarchive(context, currentUnarchived - threadIds.toSet())

            threadIds.forEach { threadId ->
                markThreadAsSpam(context, threadId, false)
                markThreadArchived(context, threadId, true)
            }
            val ids = threadIds.toSet()
            threads = threads.map {
                if (it.threadId in ids) it.copy(isArchived = true, isSpam = false) else it
            }
            saveThreadsToCache(context, threads)
        }
    }

    val performUnarchive: (List<String>) -> Unit = { threadIds ->
        scope.launch {
            val currentArchived = getManualArchive(context)
            val currentUnarchived = getManualUnarchive(context)
            
            saveManualArchive(context, currentArchived - threadIds.toSet())
            saveManualUnarchive(context, currentUnarchived + threadIds.toSet())

            threadIds.forEach { threadId ->
                markThreadArchived(context, threadId, false)
            }
            val ids = threadIds.toSet()
            threads = threads.map {
                if (it.threadId in ids) it.copy(isArchived = false) else it
            }
            saveThreadsToCache(context, threads)
        }
    }

    val performMarkAsRead: (List<String>) -> Unit = { threadIds ->
        val currentThreads = threads
        val idsSet = threadIds.toSet()
        scope.launch {
            val currentUnread = getManualUnread(context)
            saveManualUnread(context, currentUnread - idsSet)

            val now = System.currentTimeMillis()
            val timestampsToSave = threadIds.associateWith { id ->
                val threadDate = currentThreads.find { it.threadId == id }?.date ?: 0L
                maxOf(threadDate, now)
            }
            saveManualReadTimestampsBulk(context, timestampsToSave)

            withContext(Dispatchers.IO) {
                threadIds.forEach { threadId ->
                    markThreadAsRead(context, threadId)
                }
            }
            threads = threads.map {
                if (it.threadId in idsSet) it.copy(read = true) else it
            }
            saveThreadsToCache(context, threads)
        }
    }

    val performMarkAsUnread: (List<String>) -> Unit = { threadIds ->
        val idsSet = threadIds.toSet()
        scope.launch {
            val currentUnread = getManualUnread(context)
            saveManualUnread(context, currentUnread + idsSet)
            removeManualReadTimestampsBulk(context, idsSet)

            withContext(Dispatchers.IO) {
                threadIds.forEach { threadId ->
                    markThreadAsUnread(context, threadId)
                }
            }
            threads = threads.map {
                if (it.threadId in idsSet) it.copy(read = false) else it
            }
            saveThreadsToCache(context, threads)
        }
    }

    val performMarkAllAsRead: () -> Unit = {
        val currentThreads = threads
        scope.launch {
            saveManualUnread(context, emptySet())

            val now = System.currentTimeMillis()
            val timestampsToSave = currentThreads.associateWith { thread ->
                maxOf(thread.date, now)
            }.mapKeys { it.key.threadId }
            saveManualReadTimestampsBulk(context, timestampsToSave)

            withContext(Dispatchers.IO) {
                markAllThreadsAsRead(context)
            }
            threads = threads.map { it.copy(read = true) }
            saveThreadsToCache(context, threads)
            Toast.makeText(context, "All messages marked as read", Toast.LENGTH_SHORT).show()
        }
    }

    BackHandler(enabled = currentScreen != "threads" || selectedImageUri != null || selectedThreadIds.isNotEmpty()) {
        if (selectedImageUri != null) {
            selectedImageUri = null
        } else if (selectedThreadIds.isNotEmpty()) {
            selectedThreadIds = emptySet()
        } else if (currentScreen == "chat" || currentScreen == "chat_by_address") {
            currentScreen = returnToScreen
        } else {
            currentScreen = "threads"
        }
    }

    val mainThreads = remember(threads) { threads.filter { !it.isSpam && !it.isArchived } }
    val spamThreads = remember(threads) { threads.filter { it.isSpam } }
    val archivedThreads = remember(threads) { threads.filter { it.isArchived && !it.isSpam } }

    Box(modifier = Modifier.fillMaxSize()) {
        when (currentScreen) {
            "threads" -> ConversationListScreen(
                        threads = mainThreads,
                        isLoading = isLoading,
                        hasPermissions = hasRequiredPermissions,
                        view = ConversationView.MAIN,
                        selectedThreadIds = selectedThreadIds,
                        onSelectionChange = { selectedThreadIds = it },
                        onSettingsClick = { currentScreen = "settings" },
                        onSpamClick = { currentScreen = "spam" },
                        onArchiveClick = { currentScreen = "archived" },
                        onThreadClick = { thread -> 
                            clearNotificationMessages(context, thread.address)
                            selectedThreadId = thread.threadId
                            selectedContactName = thread.contactName ?: thread.address
                            selectedAddress = thread.address
                            returnToScreen = "threads"
                            currentScreen = "chat"
                            
                            // Mark as read in DB and update local state
                            if (!thread.read) {
                                scope.launch {
                                    saveManualUnread(context, getManualUnread(context) - thread.threadId)
                                    saveManualReadTimestamp(context, thread.threadId, maxOf(thread.date, System.currentTimeMillis()))
                                    markThreadAsRead(context, thread.threadId)
                                    threads = threads.map { 
                                        if (it.threadId == thread.threadId) it.copy(read = true) else it 
                                    }
                                    saveThreadsToCache(context, threads)
                                }
                            }
                        },
                        onNewChat = { currentScreen = "new_chat" },
                        onDeleteThreads = performDelete,
                        onBlockThreads = performBlock,
                        onArchiveThreads = performArchive,
                        onMarkAsReadThreads = performMarkAsRead,
                        onMarkAsUnreadThreads = performMarkAsUnread,
                        onMarkAllAsRead = performMarkAllAsRead
                    )
                    "spam" -> ConversationListScreen(
                        threads = spamThreads,
                        isLoading = isLoading,
                        hasPermissions = hasRequiredPermissions,
                        view = ConversationView.SPAM,
                        selectedThreadIds = selectedThreadIds,
                        onSelectionChange = { selectedThreadIds = it },
                        onSettingsClick = { currentScreen = "settings" },
                        onBack = { currentScreen = "threads" },
                        onThreadClick = { thread -> 
                            clearNotificationMessages(context, thread.address)
                            selectedThreadId = thread.threadId
                            selectedContactName = thread.contactName ?: thread.address
                            selectedAddress = thread.address
                            returnToScreen = "spam"
                            currentScreen = "chat"
                            if (!thread.read) {
                                scope.launch {
                                    saveManualUnread(context, getManualUnread(context) - thread.threadId)
                                    saveManualReadTimestamp(context, thread.threadId, maxOf(thread.date, System.currentTimeMillis()))
                                    markThreadAsRead(context, thread.threadId)
                                    threads = threads.map { 
                                        if (it.threadId == thread.threadId) it.copy(read = true) else it 
                                    }
                                    saveThreadsToCache(context, threads)
                                }
                            }
                        },
                        onNewChat = { currentScreen = "new_chat" },
                        onDeleteThreads = performDelete,
                        onUnblockThreads = performUnblock,
                        onArchiveThreads = performArchive,
                        onMarkAsReadThreads = performMarkAsRead,
                        onMarkAsUnreadThreads = performMarkAsUnread,
                        onMarkAllAsRead = performMarkAllAsRead
                    )
                    "archived" -> ConversationListScreen(
                        threads = archivedThreads,
                        isLoading = isLoading,
                        hasPermissions = hasRequiredPermissions,
                        view = ConversationView.ARCHIVE,
                        selectedThreadIds = selectedThreadIds,
                        onSelectionChange = { selectedThreadIds = it },
                        onSettingsClick = { currentScreen = "settings" },
                        onBack = { currentScreen = "threads" },
                        onThreadClick = { thread -> 
                            clearNotificationMessages(context, thread.address)
                            selectedThreadId = thread.threadId
                            selectedContactName = thread.contactName ?: thread.address
                            selectedAddress = thread.address
                            returnToScreen = "archived"
                            currentScreen = "chat"
                            if (!thread.read) {
                                scope.launch {
                                    saveManualUnread(context, getManualUnread(context) - thread.threadId)
                                    saveManualReadTimestamp(context, thread.threadId, maxOf(thread.date, System.currentTimeMillis()))
                                    markThreadAsRead(context, thread.threadId)
                                    threads = threads.map { 
                                        if (it.threadId == thread.threadId) it.copy(read = true) else it 
                                    }
                                    saveThreadsToCache(context, threads)
                                }
                            }
                        },
                        onNewChat = { currentScreen = "new_chat" },
                        onDeleteThreads = performDelete,
                        onUnarchiveThreads = performUnarchive,
                        onBlockThreads = performBlock,
                        onMarkAsReadThreads = performMarkAsRead,
                        onMarkAsUnreadThreads = performMarkAsUnread,
                        onMarkAllAsRead = performMarkAllAsRead
                    )
                    "chat" -> ChatScreen(
                        threadId = selectedThreadId!!,
                        contactName = selectedContactName ?: "Unknown",
                        address = selectedAddress!!,
                        refreshTrigger = refreshTrigger,
                        onBack = { currentScreen = returnToScreen },
                        onImageClick = { selectedImageUri = it },
                        view = when(returnToScreen) {
                            "spam" -> ConversationView.SPAM
                            "archived" -> ConversationView.ARCHIVE
                            else -> ConversationView.MAIN
                        },
                        onDelete = {
                            performDelete(listOf(selectedThreadId!!))
                            currentScreen = returnToScreen
                        },
                        onBlock = {
                            performBlock(listOf(MessageThread(selectedThreadId!!, selectedAddress!!, null, "", 0, true)))
                            currentScreen = returnToScreen
                        },
                        onUnblock = {
                            performUnblock(listOf(MessageThread(selectedThreadId!!, selectedAddress!!, null, "", 0, true)))
                            currentScreen = returnToScreen
                        },
                        onArchive = {
                            performArchive(listOf(selectedThreadId!!))
                            currentScreen = returnToScreen
                        },
                        onUnarchive = {
                            performUnarchive(listOf(selectedThreadId!!))
                            currentScreen = returnToScreen
                        },
                        onMarkAsUnread = {
                            performMarkAsUnread(listOf(selectedThreadId!!))
                            currentScreen = returnToScreen
                        }
                    )
                    "new_chat" -> NewChatScreen(
                        onBack = { currentScreen = "threads" },
                        onStartChat = { address ->
                            selectedAddress = address
                            selectedContactName = null
                            returnToScreen = "new_chat"
                            currentScreen = "chat_by_address"
                        }
                    )
                    "chat_by_address" -> ChatByAddressScreen(
                        address = selectedAddress!!,
                        refreshTrigger = refreshTrigger,
                        onBack = { currentScreen = returnToScreen },
                        onImageClick = { selectedImageUri = it },
                        onBlock = {
                            scope.launch {
                                val tid = fetchThreadIdByAddress(context, selectedAddress!!) ?: "-1"
                                performBlock(listOf(MessageThread(tid, selectedAddress!!, null, "", 0, true)))
                                currentScreen = returnToScreen
                            }
                        },
                        onArchive = {
                            scope.launch {
                                val tid = fetchThreadIdByAddress(context, selectedAddress!!) ?: "-1"
                                performArchive(listOf(tid))
                                currentScreen = "threads"
                            }
                        },
                        onDelete = {
                            scope.launch {
                                val tid = fetchThreadIdByAddress(context, selectedAddress!!) ?: "-1"
                                performDelete(listOf(tid))
                                currentScreen = "threads"
                            }
                        },
                        onMarkAsUnread = {
                            scope.launch {
                                val tid = fetchThreadIdByAddress(context, selectedAddress!!) ?: "-1"
                                if (tid != "-1") performMarkAsUnread(listOf(tid))
                                currentScreen = returnToScreen
                            }
                        }
                    )
                    "settings" -> SmsBlockerSettingsScreen(
                        onBack = { currentScreen = "threads" }
                    )
                }

        selectedImageUri?.let { uri ->
            FullScreenImage(uri = uri, onDismiss = { selectedImageUri = null })
        }
    }
}

@Composable
fun ThreadActionMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    actions: List<ConversationAction>,
    onAction: (ActionType) -> Unit
) {
    DropdownMenu(expanded = expanded, onDismissRequest = onDismissRequest) {
        actions.forEach { action ->
            ThreadActionMenuItem(
                text = action.label,
                icon = action.icon,
                iconTint = action.iconTint,
                onDismissRequest = onDismissRequest,
                onClick = { onAction(action.type) }
            )
        }
    }
}

@Composable
fun ThreadActionMenuItem(
    text: String,
    icon: ImageVector? = null,
    iconTint: Color = Color.Unspecified,
    onDismissRequest: () -> Unit,
    onClick: () -> Unit
) {
    DropdownMenuItem(
        text = { Text(text) },
        onClick = {
            onDismissRequest()
            onClick()
        },
        leadingIcon = icon?.let {
            { Icon(it, contentDescription = null, tint = iconTint) }
        }
    )
}

@Composable
fun ConfirmationDialog(
    title: String,
    text: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(text) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(confirmText, color = Color.Red)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun DeleteThreadConfirmationDialog(
    contactName: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    ConfirmationDialog(
        title = "Delete Conversation?",
        text = "Are you sure you want to delete the conversation with $contactName?",
        confirmText = "Delete",
        onConfirm = onConfirm,
        onDismiss = onDismiss
    )
}

@Composable
fun AppScaffold(
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit
) {
    Scaffold(
        modifier = modifier,
        topBar = topBar,
        floatingActionButton = floatingActionButton,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        content = content
    )
}

@Composable
fun BlockThreadConfirmationDialog(
    contactName: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    ConfirmationDialog(
        title = "Block & Report Spam?",
        text = "This will block $contactName and move the conversation to Spam.",
        confirmText = "Block",
        onConfirm = onConfirm,
        onDismiss = onDismiss
    )
}

private fun openContactDetails(context: Context, address: String, contactName: String) {
    try {
        val uri = Uri.withAppendedPath(ContactsContract.PhoneLookup.CONTENT_FILTER_URI, Uri.encode(address))
        val projection = arrayOf(ContactsContract.PhoneLookup._ID, ContactsContract.PhoneLookup.LOOKUP_KEY)
        var contactUri: Uri? = null

        context.contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val idIdx = cursor.getColumnIndex(ContactsContract.PhoneLookup._ID)
                val keyIdx = cursor.getColumnIndex(ContactsContract.PhoneLookup.LOOKUP_KEY)
                if (idIdx != -1 && keyIdx != -1) {
                    val id = cursor.getLong(idIdx)
                    val lookupKey = cursor.getString(keyIdx)
                    contactUri = ContactsContract.Contacts.getLookupUri(id, lookupKey)
                }
            }
        }

        val intent = if (contactUri != null) {
            Intent(Intent.ACTION_VIEW, contactUri)
        } else {
            Intent(Intent.ACTION_INSERT_OR_EDIT).apply {
                type = ContactsContract.Contacts.CONTENT_ITEM_TYPE
                putExtra(ContactsContract.Intents.Insert.PHONE, address)
                if (contactName.isNotBlank() && !contactName.equals(address, ignoreCase = true)) {
                    putExtra(ContactsContract.Intents.Insert.NAME, contactName)
                }
            }
        }
        context.startActivity(intent)
    } catch (e: Exception) {
        Log.e("SMSBlocker", "Failed to open contact details", e)
        Toast.makeText(context, "Unable to open contacts app", Toast.LENGTH_SHORT).show()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConversationDetailsDialog(
    contactName: String,
    address: String,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val isKnownContact = contactName.isNotBlank() && !contactName.equals(address, ignoreCase = true)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    modifier = Modifier.size(48.dp),
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = (if (isKnownContact) contactName else address).take(1).uppercase(),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = if (isKnownContact) contactName else "Unknown Contact",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = address,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                // Call Action
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            try {
                                val intent = Intent(Intent.ACTION_DIAL, "tel:$address".toUri())
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                Log.e("SMSBlocker", "Failed to start dialer", e)
                            }
                            onDismiss()
                        }
                        .padding(vertical = 12.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Phone,
                        contentDescription = "Call",
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = "Call $address",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }

                // Copy Number Action
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            val clip = ClipData.newPlainText("Phone Number", address)
                            clipboard.setPrimaryClip(clip)
                            Toast.makeText(context, "Phone number copied", Toast.LENGTH_SHORT).show()
                            onDismiss()
                        }
                        .padding(vertical = 12.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.ContentCopy,
                        contentDescription = "Copy number",
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = "Copy phone number",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }

                // View / Add Contact Action
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            openContactDetails(context, address, contactName)
                            onDismiss()
                        }
                        .padding(vertical = 12.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = "Contact info",
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = if (isKnownContact) "View contact" else "Add to contacts",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun ConversationListScreen(
    threads: List<MessageThread>,
    isLoading: Boolean,
    hasPermissions: Boolean,
    view: ConversationView,
    selectedThreadIds: Set<String> = emptySet(),
    onSelectionChange: (Set<String>) -> Unit = {},
    onSettingsClick: () -> Unit,
    onSpamClick: () -> Unit = {},
    onArchiveClick: () -> Unit = {},
    onBack: () -> Unit = {},
    onThreadClick: (MessageThread) -> Unit,
    onNewChat: () -> Unit,
    onDeleteThreads: (List<String>) -> Unit,
    onBlockThreads: (List<MessageThread>) -> Unit = {},
    onUnblockThreads: (List<MessageThread>) -> Unit = {},
    onArchiveThreads: (List<String>) -> Unit = {},
    onUnarchiveThreads: (List<String>) -> Unit = {},
    onMarkAsReadThreads: (List<String>) -> Unit = {},
    onMarkAsUnreadThreads: (List<String>) -> Unit = {},
    onMarkAllAsRead: () -> Unit = {}
) {
    var threadsToDelete by rememberSaveable { mutableStateOf<List<String>?>(null) }
    var threadsToBlock by rememberSaveable { mutableStateOf<List<MessageThread>?>(null) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var isSearchActive by rememberSaveable { mutableStateOf(false) }

    val actions = remember(view) {
        getConversationActions(view)
    }

    val handleBulkAction: (ActionType) -> Unit = { type ->
        val threadIds = selectedThreadIds.toList()
        when (type) {
            ActionType.DELETE -> threadsToDelete = threadIds
            ActionType.ARCHIVE -> onArchiveThreads(threadIds)
            ActionType.UNARCHIVE -> onUnarchiveThreads(threadIds)
            ActionType.BLOCK -> threadsToBlock = threads.filter { it.threadId in threadIds }
            ActionType.UNBLOCK -> onUnblockThreads(threads.filter { it.threadId in threadIds })
            ActionType.MARK_READ -> onMarkAsReadThreads(threadIds)
            ActionType.MARK_UNREAD -> onMarkAsUnreadThreads(threadIds)
        }
        onSelectionChange(emptySet())
    }

    val handleItemAction: (ActionType, MessageThread) -> Unit = { type, thread ->
        val threadIds = listOf(thread.threadId)
        when (type) {
            ActionType.DELETE -> threadsToDelete = threadIds
            ActionType.ARCHIVE -> onArchiveThreads(threadIds)
            ActionType.UNARCHIVE -> onUnarchiveThreads(threadIds)
            ActionType.BLOCK -> threadsToBlock = listOf(thread)
            ActionType.UNBLOCK -> onUnblockThreads(listOf(thread))
            ActionType.MARK_READ -> onMarkAsReadThreads(threadIds)
            ActionType.MARK_UNREAD -> onMarkAsUnreadThreads(threadIds)
        }
    }

    val filteredThreads = remember(threads, searchQuery) {
        if (searchQuery.isBlank()) {
            threads
        } else {
            threads.filter { thread ->
                (thread.contactName?.contains(searchQuery, ignoreCase = true) ?: false) ||
                thread.address.contains(searchQuery, ignoreCase = true) ||
                thread.snippet.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    AppScaffold(
        topBar = {
            if (selectedThreadIds.isNotEmpty()) {
                TopAppBar(
                    title = { Text("${selectedThreadIds.size}") },
                    navigationIcon = {
                        IconButton(onClick = { onSelectionChange(emptySet()) }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear selection")
                        }
                    },
                    actions = {
                        if (selectedThreadIds.size < filteredThreads.size) {
                            TextButton(onClick = {
                                onSelectionChange(filteredThreads.map { it.threadId }.toSet())
                            }) {
                                Text("ALL")
                            }
                        }
                        actions.forEach { action ->
                            IconButton(onClick = { handleBulkAction(action.type) }) {
                                Icon(action.icon, contentDescription = action.label)
                            }
                        }
                    }
                )
            } else if (view != ConversationView.MAIN) {
                TopAppBar(
                    title = { Text(if (view == ConversationView.SPAM) "Spam" else "Archive") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    actions = {
                        val hasUnread = remember(threads) { threads.any { !it.read } }
                        if (hasUnread) {
                            IconButton(onClick = onMarkAllAsRead) {
                                Icon(Icons.Default.DoneAll, contentDescription = "Mark all as read")
                            }
                        }
                    }
                )
            }
        },
        floatingActionButton = {
            if (!isSearchActive && view == ConversationView.MAIN && selectedThreadIds.isEmpty()) {
                FloatingActionButton(
                    onClick = onNewChat,
                    modifier = Modifier.navigationBarsPadding()
                ) {
                    Icon(Icons.Default.Add, contentDescription = "New Message")
                }
            }
        }
    ) { p ->
        Column(modifier = Modifier.fillMaxSize().padding(p)) {
            if (view == ConversationView.MAIN && selectedThreadIds.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 8.dp)
                ) {
                    SearchBar(
                        inputField = {
                            SearchBarDefaults.InputField(
                                query = searchQuery,
                                onQueryChange = { searchQuery = it },
                                onSearch = { isSearchActive = false },
                                expanded = isSearchActive,
                                onExpandedChange = { isSearchActive = it },
                                placeholder = { Text("Search messages...") },
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                                trailingIcon = {
                                    if (isSearchActive || searchQuery.isNotEmpty()) {
                                        IconButton(onClick = {
                                            if (searchQuery.isNotEmpty()) {
                                                searchQuery = ""
                                            } else {
                                                isSearchActive = false
                                            }
                                        }) {
                                            Icon(Icons.Default.Close, contentDescription = "Clear search")
                                        }
                                    } else {
                                        Row {
                                            val hasUnread = remember(threads) { threads.any { !it.read } }
                                            if (hasUnread) {
                                                IconButton(onClick = onMarkAllAsRead) {
                                                    Icon(
                                                        Icons.Default.DoneAll,
                                                        contentDescription = "Mark all as read",
                                                        tint = MaterialTheme.colorScheme.primary
                                                    )
                                                }
                                            }
                                            IconButton(onClick = onArchiveClick) {
                                                Icon(Icons.Default.Archive, contentDescription = "Archive", tint = MaterialTheme.colorScheme.outline)
                                            }
                                            IconButton(onClick = onSpamClick) {
                                                Icon(Icons.Default.Warning, contentDescription = "Spam", tint = MaterialTheme.colorScheme.outline)
                                            }
                                            IconButton(onClick = onSettingsClick) {
                                                Icon(Icons.Default.Settings, contentDescription = "Settings")
                                            }
                                        }
                                    }
                                }
                            )
                        },
                        expanded = isSearchActive,
                        onExpandedChange = { isSearchActive = it },
                        modifier = Modifier.fillMaxWidth(),
                        colors = SearchBarDefaults.colors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        )
                    ) {
                        if (isSearchActive) {
                            LazyColumn(modifier = Modifier.fillMaxSize()) {
                                items(filteredThreads, key = { it.threadId }) { thread ->
                                    ThreadItem(
                                        thread,
                                        isSelected = selectedThreadIds.contains(thread.threadId),
                                        onClick = {
                                            if (selectedThreadIds.isNotEmpty()) {
                                                val newSelection = if (selectedThreadIds.contains(thread.threadId)) {
                                                    selectedThreadIds - thread.threadId
                                                } else {
                                                    selectedThreadIds + thread.threadId
                                                }
                                                onSelectionChange(newSelection)
                                            } else {
                                                isSearchActive = false
                                                onThreadClick(thread)
                                            }
                                        },
                                        onLongClick = {
                                            onSelectionChange(selectedThreadIds + thread.threadId)
                                        },
                                        actions = actions,
                                        onAction = handleItemAction
                                    )
                                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                                }
                            }
                        }
                    }
                }
            }

            if (!isSearchActive) {
                if (!hasPermissions) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Button(onClick = onSettingsClick) {
                            Text("Grant Permissions in Settings")
                        }
                    }
                } else if (isLoading) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else if (threads.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = when (view) {
                                ConversationView.SPAM -> "No spam messages"
                                ConversationView.ARCHIVE -> "No archived messages"
                                ConversationView.MAIN -> "No messages found"
                            },
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                } else if (filteredThreads.isEmpty() && searchQuery.isNotEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No results for '$searchQuery'", style = MaterialTheme.typography.bodyLarge)
                    }
                } else {
                    val listState = rememberLazyListState()
                    val topThreadId = remember(filteredThreads) { filteredThreads.firstOrNull()?.threadId }
                    var prevTopThreadId by remember { mutableStateOf<String?>(null) }
                    
                    LaunchedEffect(topThreadId) {
                        if (prevTopThreadId != null && prevTopThreadId != topThreadId) {
                            if (listState.firstVisibleItemIndex in 1..25) {
                                listState.animateScrollToItem(0)
                            } else if (listState.firstVisibleItemIndex > 25) {
                                listState.scrollToItem(0)
                            }
                        }
                        prevTopThreadId = topThreadId
                    }

                    LazyColumn(state = listState) {
                        items(filteredThreads, key = { it.threadId }) { thread ->
                            ThreadItem(
                                thread, 
                                isSelected = selectedThreadIds.contains(thread.threadId),
                                onClick = {
                                    if (selectedThreadIds.isNotEmpty()) {
                                        val newSelection = if (selectedThreadIds.contains(thread.threadId)) {
                                            selectedThreadIds - thread.threadId
                                        } else {
                                            selectedThreadIds + thread.threadId
                                        }
                                        onSelectionChange(newSelection)
                                    } else {
                                        onThreadClick(thread)
                                    }
                                },
                                onLongClick = {
                                    onSelectionChange(selectedThreadIds + thread.threadId)
                                },
                                actions = actions,
                                onAction = handleItemAction
                            )
                            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                        }
                    }
                }
            }
        }
    }

    if (threadsToDelete != null) {
        val count = threadsToDelete!!.size
        ConfirmationDialog(
            title = if (count > 1) "Delete $count conversations?" else "Delete conversation?",
            text = "Are you sure you want to delete the selected conversation${if (count > 1) "s" else ""}?",
            confirmText = "Delete",
            onConfirm = {
                onDeleteThreads(threadsToDelete!!)
                threadsToDelete = null
            },
            onDismiss = { threadsToDelete = null }
        )
    }

    if (threadsToBlock != null) {
        val count = threadsToBlock!!.size
        ConfirmationDialog(
            title = if (count > 1) "Block $count conversations?" else "Block & Report Spam?",
            text = if (count > 1) "This will block the selected numbers and move conversations to Spam." else "This will block ${threadsToBlock!![0].contactName ?: threadsToBlock!![0].address} and move the conversation to Spam.",
            confirmText = "Block",
            onConfirm = {
                onBlockThreads(threadsToBlock!!)
                threadsToBlock = null
            },
            onDismiss = { threadsToBlock = null }
        )
    }
}

fun formatTimestamp(dateMillis: Long): String {
    val messageCal = Calendar.getInstance().apply { timeInMillis = dateMillis }
    val currentCal = Calendar.getInstance()
    val pattern = if (messageCal.get(Calendar.YEAR) != currentCal.get(Calendar.YEAR)) {
        "MMM d, yyyy, HH:mm"
    } else {
        "MMM d, HH:mm"
    }
    return SimpleDateFormat(pattern, Locale.getDefault()).format(Date(dateMillis))
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ThreadItem(
    thread: MessageThread, 
    isSelected: Boolean,
    onClick: () -> Unit, 
    onLongClick: () -> Unit,
    actions: List<ConversationAction>,
    onAction: (ActionType, MessageThread) -> Unit
) {
    val formattedDate = remember(thread.date) { formatTimestamp(thread.date) }
    var showMenu by remember { mutableStateOf(false) }
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier.size(40.dp),
            shape = RoundedCornerShape(20.dp),
            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (isSelected) {
                    Icon(
                        Icons.Default.Check, 
                        contentDescription = null, 
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(
                        text = (thread.contactName ?: thread.address).take(1).uppercase(),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = thread.contactName ?: thread.address,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (!thread.read) FontWeight.Bold else FontWeight.Normal,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = formattedDate,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline
                )
            }
            Text(
                text = thread.snippet,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = if (!thread.read) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        
        val itemActions = remember(actions, thread.read) {
            actions.filter { action ->
                if (thread.read) {
                    action.type != ActionType.MARK_READ
                } else {
                    action.type != ActionType.MARK_UNREAD
                }
            }
        }

        Box {
            IconButton(onClick = { showMenu = true }) {
                Icon(
                    Icons.Default.MoreVert,
                    contentDescription = "More options",
                    tint = MaterialTheme.colorScheme.outline
                )
            }
            if (showMenu) {
                ThreadActionMenu(
                    expanded = true,
                    onDismissRequest = { showMenu = false },
                    actions = itemActions,
                    onAction = { onAction(it, thread) }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewChatScreen(onBack: () -> Unit, onStartChat: (String) -> Unit) {
    val context = LocalContext.current
    var query by rememberSaveable { mutableStateOf("") }
    var allContacts by remember { mutableStateOf<List<Contact>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        allContacts = fetchAllContacts(context)
        isLoading = false
    }

    val filteredContacts = remember(query, allContacts) {
        if (query.isBlank()) {
            allContacts
        } else {
            allContacts.filter {
                it.name.contains(query, ignoreCase = true) ||
                        it.number.contains(query, ignoreCase = true)
            }
        }
    }

    AppScaffold(
        topBar = {
            TopAppBar(
                title = { Text("New Message") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { p ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(p)
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom))
                .padding(horizontal = 16.dp)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("To: Name or number") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                trailingIcon = {
                    val isNumber = remember(query) {
                        query.isNotBlank() && 
                        query.any { it.isDigit() } && 
                        query.all { it.isDigit() || "+-() ".contains(it) }
                    }
                    if (isNumber) {
                        IconButton(onClick = {
                            onStartChat(query)
                        }) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Start Chat")
                        }
                    }
                }
            )
            
            Spacer(modifier = Modifier.height(8.dp))

            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(filteredContacts) { contact ->
                        ContactItem(contact = contact, onClick = { onStartChat(contact.number) })
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
                    }
                }
            }
        }
    }
}

@Composable
fun ContactItem(contact: Contact, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier.size(40.dp),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = contact.name.take(1).uppercase(),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(text = contact.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
            Text(text = contact.number, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.outline)
        }
    }
}

private suspend fun fetchAllContacts(context: Context): List<Contact> = withContext(Dispatchers.IO) {
    val contacts = mutableListOf<Contact>()
    val contentResolver = context.contentResolver
    val uri = ContactsContract.CommonDataKinds.Phone.CONTENT_URI
    val projection = arrayOf(
        ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
        ContactsContract.CommonDataKinds.Phone.NUMBER
    )

    try {
        contentResolver.query(uri, projection, null, null, "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} ASC")?.use { cursor ->
            val nameIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
            val numberIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
            while (cursor.moveToNext()) {
                val name = cursor.getString(nameIdx) ?: "Unknown"
                val number = cursor.getString(numberIdx) ?: continue
                contacts.add(Contact(name, number))
            }
        }
    } catch (e: Exception) {
        Log.e("SMSBlocker", "Error fetching contacts", e)
    }
    // De-duplicate by normalized number
    contacts.distinctBy { it.number.replace(Regex("[^0-9+]"), "") }
}

@Composable
fun ChatByAddressScreen(
    address: String, 
    refreshTrigger: Int = 0, 
    onBack: () -> Unit, 
    onImageClick: (Uri) -> Unit, 
    onBlock: () -> Unit = {},
    onArchive: () -> Unit = {},
    onDelete: () -> Unit = {},
    onMarkAsUnread: () -> Unit = {}
) {
    val context = LocalContext.current
    var threadId by rememberSaveable(address) { mutableStateOf<String?>(null) }
    var contactName by rememberSaveable(address) { mutableStateOf(address) }

    LaunchedEffect(address) {
        threadId = fetchThreadIdByAddress(context, address)
        contactName = fetchContactName(context.contentResolver, address) ?: address
    }

    ChatScreen(
        threadId = threadId ?: "-1", 
        contactName = contactName, 
        address = address, 
        refreshTrigger = refreshTrigger, 
        onBack = onBack, 
        onImageClick = onImageClick, 
        onBlock = onBlock,
        onArchive = onArchive,
        onDelete = onDelete,
        onMarkAsUnread = onMarkAsUnread
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    threadId: String, 
    contactName: String, 
    address: String, 
    refreshTrigger: Int = 0, 
    onBack: () -> Unit, 
    onImageClick: (Uri) -> Unit,
    view: ConversationView = ConversationView.MAIN,
    onDelete: () -> Unit = {},
    onBlock: () -> Unit = {},
    onUnblock: () -> Unit = {},
    onArchive: () -> Unit = {},
    onUnarchive: () -> Unit = {},
    onMarkAsUnread: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var currentThreadId by rememberSaveable(threadId) { mutableStateOf(threadId) }
    var messages by rememberSaveable(currentThreadId) { mutableStateOf(messageCache[currentThreadId] ?: emptyList()) }
    var textValue by rememberSaveable { mutableStateOf("") }
    var attachedUri by rememberSaveable { mutableStateOf<Uri?>(null) }
    val listState = rememberLazyListState()
    var isLoading by remember(currentThreadId) { mutableStateOf(currentThreadId != "-1" && messages.isEmpty()) }
    var showBlockDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showDetailsDialog by remember { mutableStateOf(false) }
    var selectedMessageForReaction by remember { mutableStateOf<ChatMessage?>(null) }

    val handleReaction: (ChatMessage, String) -> Unit = { msg, emoji ->
        val isMedia = msg.imageUri != null && msg.body.isBlank()
        val rawSnippet = if (msg.body.isNotBlank()) {
            if (msg.body.length > 60) msg.body.take(60) else msg.body
        } else if (msg.imageUri != null) {
            if (msg.isVideo) "a video" else "an image"
        } else {
            "a message"
        }

        val isRemoving = msg.reactions.contains(emoji)
        val reactionTextWithoutTag = if (isRemoving) {
            if (isMedia) {
                "Removed $emoji from $rawSnippet"
            } else {
                "Removed $emoji from “$rawSnippet”"
            }
        } else {
            if (isMedia) {
                when (emoji) {
                    "👍" -> "Liked $rawSnippet"
                    "❤️" -> "Loved $rawSnippet"
                    "😂" -> "Laughed at $rawSnippet"
                    "👎" -> "Disliked $rawSnippet"
                    "‼️" -> "Emphasized $rawSnippet"
                    "❓" -> "Questioned $rawSnippet"
                    else -> "Reacted $emoji to $rawSnippet"
                }
            } else {
                when (emoji) {
                    "👍" -> "Liked “$rawSnippet”"
                    "❤️" -> "Loved “$rawSnippet”"
                    "😂" -> "Laughed at “$rawSnippet”"
                    "👎" -> "Disliked “$rawSnippet”"
                    "‼️" -> "Emphasized “$rawSnippet”"
                    "❓" -> "Questioned “$rawSnippet”"
                    else -> "Reacted $emoji to “$rawSnippet”"
                }
            }
        }

        val hiddenTag = encodeHiddenTimestamp(msg.date)
        val fullReactionText = "$reactionTextWithoutTag$hiddenTag"

        // Immediate local UI update & persistent storage
        val updatedReactions = msg.reactions.toMutableList()
        if (isRemoving) {
            updatedReactions.remove(emoji)
        } else {
            if (!updatedReactions.contains(emoji)) {
                updatedReactions.add(emoji)
            }
        }
        saveLocalReaction(context, currentThreadId, msg.id, updatedReactions)
        messages = messages.map {
            if (it.id == msg.id) it.copy(reactions = updatedReactions) else it
        }
        messageCache[currentThreadId] = messages

        scope.launch {
            sendMessage(
                context,
                address,
                fullReactionText,
                if (currentThreadId == "-1") null else currentThreadId
            )
            if (currentThreadId == "-1") {
                currentThreadId = fetchThreadIdByAddress(context, address) ?: "-1"
            }
            if (currentThreadId != "-1") {
                val fetched = fetchMessagesForThread(context, currentThreadId)
                messages = fetched
                messageCache[currentThreadId] = fetched
            }
        }
    }

    val attachmentPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            attachedUri = uri
        }
    }

    val actions = remember(view) {
        getConversationActions(view)
    }

    val chatActions = remember(actions) {
        actions.filter { it.type != ActionType.MARK_READ }
    }

    LaunchedEffect(currentThreadId, address) {
        if (messages.isEmpty()) {
            isLoading = true
        }
        var targetThreadId = currentThreadId
        
        if (targetThreadId == "-1" && address.isNotBlank()) {
            // Try resolving the thread ID one more time if it was passed as -1
            val resolvedId = fetchThreadIdByAddress(context, address)
            if (resolvedId != null) {
                targetThreadId = resolvedId
                currentThreadId = resolvedId
            }
        }

        if (targetThreadId != "-1") {
            Log.d("SMSBlocker", "Fetching messages for thread: $targetThreadId")
            
            // Fast initial load of recent messages if cache is empty
            if (messages.isEmpty()) {
                val recent = fetchMessagesForThread(context, targetThreadId, limit = 30)
                if (recent.isNotEmpty()) {
                    messages = recent
                    isLoading = false
                }
            }

            // Load full history in background
            val fullList = fetchMessagesForThread(context, targetThreadId, limit = null)
            messages = fullList
            messageCache[targetThreadId] = fullList
        } else {
            Log.d("SMSBlocker", "No thread ID for address: $address, showing empty chat")
            messages = emptyList()
        }
        isLoading = false
    }

    LaunchedEffect(refreshTrigger) {
        if (refreshTrigger > 0) {
            var targetId = currentThreadId
            if (targetId == "-1" && address.isNotBlank()) {
                val resolvedId = fetchThreadIdByAddress(context, address)
                if (resolvedId != null) {
                    targetId = resolvedId
                    currentThreadId = resolvedId
                }
            }
            if (targetId != "-1") {
                val fullList = fetchMessagesForThread(context, targetId, limit = null)
                messages = fullList
                messageCache[targetId] = fullList
                markThreadAsRead(context, targetId)
            }
        }
    }

    LaunchedEffect(currentThreadId) {
        if (currentThreadId != "-1") {
            markThreadAsRead(context, currentThreadId)
        }
    }

    var prevMessagesSize by remember { mutableIntStateOf(0) }
    LaunchedEffect(messages.size) {
        if (prevMessagesSize > 0 && messages.size > prevMessagesSize) {
            if (listState.firstVisibleItemIndex <= 5) {
                listState.animateScrollToItem(0)
            }
        }
        prevMessagesSize = messages.size
    }

    AppScaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showDetailsDialog = true }
                    ) {
                        Text(
                            text = contactName,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (address.isNotBlank() && !contactName.equals(address, ignoreCase = true)) {
                            Text(
                                text = address,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    var showMenu by remember { mutableStateOf(false) }
                    IconButton(onClick = { showMenu = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "More options")
                    }
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Details & Contact") },
                            onClick = {
                                showMenu = false
                                showDetailsDialog = true
                            },
                            leadingIcon = {
                                Icon(Icons.Default.Info, contentDescription = null)
                            }
                        )
                        chatActions.forEach { action ->
                            ThreadActionMenuItem(
                                text = action.label,
                                icon = action.icon,
                                iconTint = action.iconTint,
                                onDismissRequest = { showMenu = false },
                                onClick = {
                                    when (action.type) {
                                        ActionType.DELETE -> showDeleteDialog = true
                                        ActionType.ARCHIVE -> onArchive()
                                        ActionType.UNARCHIVE -> onUnarchive()
                                        ActionType.BLOCK -> showBlockDialog = true
                                        ActionType.UNBLOCK -> onUnblock()
                                        ActionType.MARK_READ -> {}
                                        ActionType.MARK_UNREAD -> onMarkAsUnread()
                                    }
                                }
                            )
                        }
                    }
                }
            )
        }
    ) { p ->
        val density = LocalDensity.current
        val isImeVisible = WindowInsets.ime.getBottom(density) > 0

        LaunchedEffect(isImeVisible) {
            if (isImeVisible && messages.isNotEmpty()) {
                listState.animateScrollToItem(0)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(p)
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom))
        ) {
            if (showDetailsDialog) {
                ConversationDetailsDialog(
                    contactName = contactName,
                    address = address,
                    onDismiss = { showDetailsDialog = false }
                )
            }

            if (showBlockDialog) {
                BlockThreadConfirmationDialog(
                    contactName = contactName,
                    onConfirm = {
                        showBlockDialog = false
                        onBlock()
                    },
                    onDismiss = { showBlockDialog = false }
                )
            }

            if (showDeleteDialog) {
                DeleteThreadConfirmationDialog(
                    contactName = contactName,
                    onConfirm = {
                        showDeleteDialog = false
                        onDelete()
                    },
                    onDismiss = { showDeleteDialog = false }
                )
            }

            selectedMessageForReaction?.let { msg ->
                MessageReactionDialog(
                    message = msg,
                    onDismiss = { selectedMessageForReaction = null },
                    onSelectEmoji = { emoji ->
                        handleReaction(msg, emoji)
                        selectedMessageForReaction = null
                    },
                    onCopyText = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        val clip = ClipData.newPlainText("Message", msg.body)
                        clipboard.setPrimaryClip(clip)
                        Toast.makeText(context, "Text copied", Toast.LENGTH_SHORT).show()
                    }
                )
            }

            Box(modifier = Modifier.weight(1f)) {
                if (isLoading && messages.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                    state = listState,
                    reverseLayout = true
                ) {
                    items(messages.asReversed(), key = { it.id }) { message ->
                        MessageBubble(
                            message = message,
                            onImageClick = onImageClick,
                            onShowReactionPicker = { selectedMessageForReaction = it }
                        )
                    }
                }
            }

            if (attachedUri != null) {
                val isVideo = remember(attachedUri) { isVideoUri(context, attachedUri!!) }
                val videoThumbnail = if (isVideo) rememberVideoThumbnail(attachedUri) else null
                val previewModel: Any = if (isVideo) (videoThumbnail ?: attachedUri!!) else attachedUri!!

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (previewModel is Bitmap) {
                                    Image(
                                        bitmap = previewModel.asImageBitmap(),
                                        contentDescription = "Attachment preview",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    AsyncImage(
                                        model = previewModel,
                                        contentDescription = "Attachment preview",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                                if (isVideo) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color.Black.copy(alpha = 0.6f),
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                Icons.Default.PlayArrow,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isVideo) "Video attachment added" else "Attachment added",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = attachedUri?.lastPathSegment ?: "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(onClick = { attachedUri = null }) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Remove attachment"
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { attachmentPickerLauncher.launch("*/*") }
                ) {
                    Icon(
                        Icons.Default.AttachFile,
                        contentDescription = "Attach file or image",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                TextField(
                    value = textValue,
                    onValueChange = { textValue = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Text message") },
                    shape = RoundedCornerShape(24.dp),
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    colors = TextFieldDefaults.colors(
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    )
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        if (textValue.isNotBlank() || attachedUri != null) {
                            val body = textValue
                            val uriToSend = attachedUri
                            val isVideoToSend = if (uriToSend != null) isVideoUri(context, uriToSend) else false
                            textValue = ""
                            attachedUri = null

                            // Optimistically add sent message to UI immediately
                            val tempMessage = ChatMessage(
                                id = "temp_${System.currentTimeMillis()}",
                                body = body,
                                date = System.currentTimeMillis(),
                                isMe = true,
                                imageUri = uriToSend,
                                isVideo = isVideoToSend
                            )
                            messages = messages + tempMessage
                            if (currentThreadId != "-1") {
                                messageCache[currentThreadId] = messages
                            }

                            scope.launch {
                                listState.animateScrollToItem(0)
                                if (uriToSend != null) {
                                    sendMmsMessage(
                                        context,
                                        address,
                                        body,
                                        uriToSend,
                                        if (currentThreadId == "-1") null else currentThreadId
                                    )
                                } else {
                                    sendMessage(
                                        context,
                                        address,
                                        body,
                                        if (currentThreadId == "-1") null else currentThreadId
                                    )
                                }
                                if (currentThreadId == "-1") {
                                    currentThreadId = fetchThreadIdByAddress(context, address) ?: "-1"
                                }
                                if (currentThreadId != "-1") {
                                    val fetched = fetchMessagesForThread(context, currentThreadId)
                                    messages = fetched
                                    messageCache[currentThreadId] = fetched
                                }
                            }
                        }
                    },
                    enabled = textValue.isNotBlank() || attachedUri != null
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@Composable
fun MessageReactionDialog(
    message: ChatMessage,
    onDismiss: () -> Unit,
    onSelectEmoji: (String) -> Unit,
    onCopyText: (() -> Unit)? = null
) {
    val emojis = listOf("👍", "❤️", "😂", "😮", "😢", "😡", "👎", "‼️", "❓")
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Reactions",
                style = MaterialTheme.typography.titleMedium
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                if (message.body.isNotBlank()) {
                    Text(
                        text = "\"${message.body.take(100)}${if (message.body.length > 100) "..." else ""}\"",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                }
                
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    emojis.take(5).forEach { emoji ->
                        val isSelected = message.reactions.contains(emoji)
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            border = if (isSelected) androidx.compose.foundation.BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                            modifier = Modifier
                                .size(42.dp)
                                .clickable {
                                    onSelectEmoji(emoji)
                                    onDismiss()
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(text = emoji, fontSize = 20.sp)
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    emojis.drop(5).forEach { emoji ->
                        val isSelected = message.reactions.contains(emoji)
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            border = if (isSelected) androidx.compose.foundation.BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                            modifier = Modifier
                                .size(42.dp)
                                .clickable {
                                    onSelectEmoji(emoji)
                                    onDismiss()
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(text = emoji, fontSize = 20.sp)
                            }
                        }
                    }
                }
                
                if (onCopyText != null && message.body.isNotBlank()) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onCopyText()
                                onDismiss()
                            }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.ContentCopy,
                            contentDescription = "Copy text",
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Copy text", style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MessageBubble(
    message: ChatMessage,
    onImageClick: (Uri) -> Unit,
    onShowReactionPicker: (ChatMessage) -> Unit = {}
) {
    val context = LocalContext.current
    val alignment = if (message.isMe) Alignment.CenterEnd else Alignment.CenterStart
    val color = if (message.isMe) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer
    val textColor = if (message.isMe) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSecondaryContainer
    val formattedDate = remember(message.date) { formatTimestamp(message.date) }
    
    val bubbleShape = if (message.isMe) {
        RoundedCornerShape(16.dp, 16.dp, 2.dp, 16.dp)
    } else {
        RoundedCornerShape(16.dp, 16.dp, 16.dp, 2.dp)
    }

    Box(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), contentAlignment = alignment) {
        Column(horizontalAlignment = if (message.isMe) Alignment.End else Alignment.Start) {
            Surface(
                color = color,
                shape = bubbleShape,
                shadowElevation = 1.dp,
                modifier = Modifier.combinedClickable(
                    onClick = { },
                    onLongClick = { onShowReactionPicker(message) }
                )
            ) {
                SelectionContainer {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                        if (message.imageUri != null) {
                            val imageModel = if (message.isVideo) {
                                rememberVideoThumbnail(message.imageUri)
                            } else {
                                rememberMmsImage(message.imageUri)
                            }

                            Box(
                                modifier = Modifier
                                    .padding(bottom = 4.dp)
                                    .sizeIn(maxWidth = 240.dp, maxHeight = 320.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .clickable {
                                        if (message.isVideo) {
                                            openVideo(context, message.imageUri)
                                        } else {
                                            onImageClick(message.imageUri)
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (imageModel is Bitmap) {
                                    Image(
                                        bitmap = imageModel.asImageBitmap(),
                                        contentDescription = if (message.isVideo) "Video attachment" else "Image attachment",
                                        modifier = Modifier.fillMaxWidth(),
                                        contentScale = ContentScale.Fit
                                    )
                                } else {
                                    CircularProgressIndicator(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .padding(4.dp),
                                        strokeWidth = 2.dp
                                    )
                                }
                                if (message.isVideo) {
                                    Surface(
                                        shape = RoundedCornerShape(24.dp),
                                        color = Color.Black.copy(alpha = 0.6f),
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                Icons.Default.PlayArrow,
                                                contentDescription = "Play video",
                                                tint = Color.White,
                                                modifier = Modifier.size(32.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        if (message.body.isNotBlank()) {
                            val uriHandler = LocalUriHandler.current
                            var textLayoutResult by remember { mutableStateOf<TextLayoutResult?>(null) }
                            val annotatedString = buildAnnotatedString {
                                val text = message.body
                                val matcher = Patterns.WEB_URL.matcher(text)
                                var lastIndex = 0
                                while (matcher.find()) {
                                    append(text.substring(lastIndex, matcher.start()))
                                    val url = matcher.group()
                                    val start = this.length
                                    append(url)
                                    addLink(
                                        LinkAnnotation.Url(
                                            url = url,
                                            styles = TextLinkStyles(
                                                style = SpanStyle(
                                                    color = if (message.isMe) Color.White else MaterialTheme.colorScheme.primary,
                                                    textDecoration = TextDecoration.Underline
                                                )
                                            )
                                        ),
                                        start,
                                        this.length
                                    )
                                    lastIndex = matcher.end()
                                }
                                append(text.substring(lastIndex))
                            }
                            Text(
                                text = annotatedString,
                                color = textColor,
                                style = MaterialTheme.typography.bodyLarge,
                                onTextLayout = { textLayoutResult = it },
                                modifier = Modifier.pointerInput(annotatedString) {
                                    awaitEachGesture {
                                        val down = awaitFirstDown(requireUnconsumed = false)
                                        val up = waitForUpOrCancellation()
                                        if (up != null && down.id == up.id) {
                                            textLayoutResult?.let { layoutResult ->
                                                val position = layoutResult.getOffsetForPosition(up.position)
                                                annotatedString.getLinkAnnotations(position, position).firstOrNull()?.let { annotation ->
                                                    (annotation.item as? LinkAnnotation.Url)?.let { urlAnnotation ->
                                                        try {
                                                            uriHandler.openUri(urlAnnotation.url)
                                                            up.consume()
                                                        } catch (e: Exception) {
                                                            Log.e("SMSBlocker", "Failed to open link: ${urlAnnotation.url}", e)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            )
                        }
                        
                        val otpCode = remember(message.body) { extractOtp(message.body) }
                        if (otpCode != null) {
                            Spacer(modifier = Modifier.height(4.dp))
                            AssistChip(
                                onClick = {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    val clip = ClipData.newPlainText("OTP Code", otpCode)
                                    clipboard.setPrimaryClip(clip)
                                    Toast.makeText(context, "Code copied", Toast.LENGTH_SHORT).show()
                                },
                                label = { Text("Copy $otpCode", color = textColor) },
                                leadingIcon = {
                                    Icon(
                                        Icons.Default.ContentCopy,
                                        contentDescription = null,
                                        modifier = Modifier.size(AssistChipDefaults.IconSize),
                                        tint = textColor
                                    )
                                },
                                colors = AssistChipDefaults.assistChipColors(
                                    labelColor = textColor,
                                    leadingIconContentColor = textColor,
                                    containerColor = if (message.isMe) color.copy(alpha = 0.8f) else color.copy(alpha = 0.5f)
                                ),
                                border = androidx.compose.foundation.BorderStroke(1.dp, textColor.copy(alpha = 0.3f))
                            )
                        }

                        Text(
                            text = formattedDate,
                            color = textColor.copy(alpha = 0.7f),
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier
                                .align(Alignment.End)
                                .padding(top = 2.dp),
                            fontSize = 10.sp
                        )
                    }
                }
            }
            
            if (message.reactions.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .clickable { onShowReactionPicker(message) }
                ) {
                    message.reactions.forEach { emoji ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            tonalElevation = 2.dp,
                            border = androidx.compose.foundation.BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Text(
                                text = emoji,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                                fontSize = 12.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(2.dp))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun SmsBlockerSettingsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val packageName = context.packageName
    val scope = rememberCoroutineScope()
    
    var isScanning by remember { mutableStateOf(false) }
    var showReportDialog by remember { mutableStateOf(false) }
    var scanReport by remember { mutableStateOf<ScanReportResult?>(null) }

    var isDefaultSmsApp by remember {
        mutableStateOf(Telephony.Sms.getDefaultSmsPackage(context) == packageName)
    }

    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECEIVE_SMS) == PackageManager.PERMISSION_GRANTED &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_SMS) == PackageManager.PERMISSION_GRANTED &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED
        )
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                isDefaultSmsApp = Telephony.Sms.getDefaultSmsPackage(context) == packageName
                hasPermission = ContextCompat.checkSelfPermission(context, Manifest.permission.RECEIVE_SMS) == PackageManager.PERMISSION_GRANTED &&
                                ContextCompat.checkSelfPermission(context, Manifest.permission.READ_SMS) == PackageManager.PERMISSION_GRANTED &&
                                ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val keywords = remember { 
        mutableStateListOf<String>().apply { addAll(getBlockerKeywords(context)) }
    }
    var newKeyword by rememberSaveable { mutableStateOf("") }

    val defaultAppLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        isDefaultSmsApp = Telephony.Sms.getDefaultSmsPackage(context) == packageName
    }

    AppScaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { p ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(p)
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom))
                .padding(horizontal = 16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Text("Blocker Settings", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(16.dp))
            
            StatusRow(label = "Permissions", status = hasPermission)
            StatusRow(label = "Default SMS App", status = isDefaultSmsApp)
            
            Button(onClick = {
                val intent = Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", packageName, null)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            }, modifier = Modifier.fillMaxWidth().padding(top = 16.dp)) {
                Text("Manage Permissions in Settings")
            }

            if (!isDefaultSmsApp) {
                Button(onClick = {
                    try {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                            val roleManager = context.getSystemService(RoleManager::class.java)
                            if (roleManager?.isRoleAvailable(RoleManager.ROLE_SMS) == true) {
                                val intent = roleManager.createRequestRoleIntent(RoleManager.ROLE_SMS)
                                defaultAppLauncher.launch(intent)
                            }
                        } else {
                            @Suppress("DEPRECATION")
                            val intent = Intent(Telephony.Sms.Intents.ACTION_CHANGE_DEFAULT).apply {
                                putExtra(Telephony.Sms.Intents.EXTRA_PACKAGE_NAME, packageName)
                            }
                            defaultAppLauncher.launch(intent)
                        }
                    } catch (e: Exception) {
                        Log.e("SMSBlocker", "Failed to request default SMS app", e)
                    }
                }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                    Text("Set as Default SMS App")
                }
            }
            
            HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

            var carrierReporting by remember { mutableStateOf(isCarrierReportingEnabled(context)) }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Carrier Spam Reporting (7726)", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Automatically report blocked spam numbers & text to the universal 7726 carrier shortcode.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = carrierReporting,
                    onCheckedChange = { enabled ->
                        carrierReporting = enabled
                        setCarrierReportingEnabled(context, enabled)
                    }
                )
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))
            
            Text("Blocking Keywords", style = MaterialTheme.typography.titleLarge)
            Text("Messages containing these words will be blocked", style = MaterialTheme.typography.bodySmall)
            
            Row(modifier = Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = newKeyword,
                    onValueChange = { newKeyword = it },
                    label = { Text("Add keyword") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        if (newKeyword.isNotBlank() && !keywords.contains(newKeyword)) {
                            keywords.add(newKeyword)
                            saveBlockerKeywords(context, keywords.toSet())
                            newKeyword = ""
                        }
                    },
                    enabled = newKeyword.isNotBlank()
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add")
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)
            ) {
                keywords.forEach { keyword ->
                    AssistChip(
                        onClick = { },
                        label = { Text(keyword) },
                        trailingIcon = {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Remove",
                                modifier = Modifier.clickable {
                                    keywords.remove(keyword)
                                    saveBlockerKeywords(context, keywords.toSet())
                                }.padding(4.dp)
                            )
                        },
                        colors = AssistChipDefaults.assistChipColors(
                            labelColor = MaterialTheme.colorScheme.error
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    isScanning = true
                    scope.launch {
                        val result = scanAndApplyBlockingRules(context)
                        scanReport = result
                        isScanning = false
                        showReportDialog = true
                    }
                },
                enabled = !isScanning && keywords.isNotEmpty(),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isScanning) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Scanning messages...")
                } else {
                    Icon(Icons.Default.Search, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Apply Rules to Existing Messages")
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
            Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                Text("Back to Messages")
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showReportDialog && scanReport != null) {
        val report = scanReport!!
        AlertDialog(
            onDismissRequest = { showReportDialog = false },
            title = {
                Text("Scan & Apply Report")
            },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text(
                        text = "Scanned ${report.totalMessagesScanned} message(s) across ${report.totalThreadsScanned} conversation(s).",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    if (report.matchedThreadsCount == 0) {
                        Text(
                            text = "No conversations matched any of the current blocking keywords.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Text(
                            text = "Found ${report.matchedThreadsCount} conversation(s) containing keyword(s) and moved them to Spam:",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        report.matchedDetails.forEach { item ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = "Sender: ${item.address}",
                                        fontWeight = FontWeight.SemiBold,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Text(
                                        text = "Matched keyword: \"${item.matchedKeyword}\"",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "\"${item.snippet}\"",
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showReportDialog = false }) {
                    Text("OK")
                }
            }
        )
    }
}
}

@Composable
fun StatusRow(label: String, status: Boolean) {
    Text("$label: ${if (status) "✅" else "❌"}")
}

private fun saveThreadsToCache(context: Context, threads: List<MessageThread>) {
    val prefs = context.getSharedPreferences("threads_cache", Context.MODE_PRIVATE)
    // Cache up to 100 threads to match fetch limit and prevent bounce-back on deeper threads
    val serialized = threads.take(100).joinToString("||") { 
        val snippet = it.snippet.replace("|", " ").replace("\n", " ")
        "${it.threadId}|${it.address}|${it.contactName ?: ""}|$snippet|${it.date}|${it.read}|${it.isSpam}|${it.isArchived}" 
    }
    prefs.edit { putString("cached_list", serialized) }
}

private fun loadThreadsFromCache(context: Context): List<MessageThread> {
    val prefs = context.getSharedPreferences("threads_cache", Context.MODE_PRIVATE)
    val serialized = prefs.getString("cached_list", null) ?: return emptyList()
    return try {
        serialized.split("||").mapNotNull {
            val parts = it.split("|")
            if (parts.size < 6) return@mapNotNull null
            MessageThread(
                parts[0], 
                parts[1], 
                parts[2].ifBlank { null }, 
                parts[3], 
                parts[4].toLongOrNull() ?: 0L,
                parts[5].toBoolean(),
                if (parts.size > 6) parts[6].toBoolean() else false,
                if (parts.size > 7) parts[7].toBoolean() else false
            )
        }.sortedByDescending { it.date }
    } catch (_: Exception) {
        emptyList()
    }
}

private suspend fun fetchLatestThreadTimestamps(context: Context): Map<String, Long> = withContext(Dispatchers.IO) {
    val timestamps = mutableMapOf<String, Long>()
    try {
        // Querying both SMS and MMS tables for latest activity
        val smsUri = Telephony.Sms.CONTENT_URI
        val mmsUri = Telephony.Mms.CONTENT_URI
        
        context.contentResolver.query(
            smsUri,
            arrayOf(Telephony.Sms.THREAD_ID, Telephony.Sms.DATE),
            null, null, "date DESC LIMIT 20"
        )?.use { c ->
            val tidIdx = c.getColumnIndex(Telephony.Sms.THREAD_ID)
            val dateIdx = c.getColumnIndex(Telephony.Sms.DATE)
            while (c.moveToNext()) {
                val tid = c.getString(tidIdx)
                var date = c.getLong(dateIdx)
                if (date < 10000000000L) date *= 1000
                if (tid != null) {
                    timestamps[tid] = maxOf(timestamps[tid] ?: 0L, date)
                }
            }
        }
        
        context.contentResolver.query(
            mmsUri,
            arrayOf(Telephony.Mms.THREAD_ID, Telephony.Mms.DATE),
            null, null, "date DESC LIMIT 20"
        )?.use { c ->
            val tidIdx = c.getColumnIndex(Telephony.Mms.THREAD_ID)
            val dateIdx = c.getColumnIndex(Telephony.Mms.DATE)
            while (c.moveToNext()) {
                val tid = c.getString(tidIdx)
                val date = c.getLong(dateIdx) * 1000 // MMS date is always in seconds
                if (tid != null) {
                    timestamps[tid] = maxOf(timestamps[tid] ?: 0L, date)
                }
            }
        }
    } catch (_: Exception) {}
    timestamps
}

private suspend fun fetchThreadsFast(context: Context, contactCache: Map<String, String>): List<MessageThread> = withContext(Dispatchers.IO) {
    val contentResolver: ContentResolver = context.contentResolver
    // Use simple=true and a limited projection for speed. 
    val uri = "content://mms-sms/conversations?simple=true".toUri()
    val projection = arrayOf("_id", "snippet", "date", "read", "recipient_ids", "type", "archived")
    // Fetch a larger batch to account for mixed unit (s vs ms) sorting issues in SQL
    val sortOrder = "date DESC LIMIT 250"

    val baseThreadsMap = mutableMapOf<String, MessageThread>()
    val recipientIdSet = mutableSetOf<String>()

    try {
        contentResolver.query(uri, projection, null, null, sortOrder)?.use { c ->
            val idIdx = c.getColumnIndex("_id")
            val snippetIdx = c.getColumnIndex("snippet")
            val dateIdx = c.getColumnIndex("date")
            val readIdx = c.getColumnIndex("read")
            val recipientIdsIdx = c.getColumnIndex("recipient_ids")
            val typeIdx = c.getColumnIndex("type")
            val archivedIdx = c.getColumnIndex("archived")
            
            while (c.moveToNext()) {
                val threadId = c.getString(idIdx) ?: continue

                val snippet = c.getString(snippetIdx) ?: ""
                var date = c.getLong(dateIdx)
                // Normalize dates: MMS is often in seconds, while SMS is in milliseconds
                if (date < 10000000000L) date *= 1000
                
                // Cap date to prevent future-dated messages from sticking to the top
                val now = System.currentTimeMillis()
                if (date > now + 60000) date = now

                val read = c.getInt(readIdx) == 1
                val recipientIds = c.getString(recipientIdsIdx) ?: ""
                val type = if (typeIdx != -1) c.getInt(typeIdx) else 0
                val archived = if (archivedIdx != -1) c.getInt(archivedIdx) == 1 else false
                
                val firstId = recipientIds.split(" ").firstOrNull() ?: ""
                if (firstId.isNotBlank()) recipientIdSet.add(firstId)
                
                // type 4 = Spam, type 2 = Archived (common values)
                val isSpam = type == 4
                val isArchived = archived || type == 2

                baseThreadsMap[threadId] = MessageThread(
                    threadId = threadId, 
                    address = firstId, 
                    contactName = null, 
                    snippet = snippet, 
                    date = date, 
                    read = read, 
                    isSpam = isSpam, 
                    isArchived = isArchived
                )
            }
        }
    } catch (e: Exception) {
        Log.e("SMSBlocker", "Failed to query conversations", e)
    }

    val addrMap = mutableMapOf<String, String>()
    if (recipientIdSet.isNotEmpty()) {
        val selection = "_id IN (${recipientIdSet.joinToString(",")})"
        try {
            contentResolver.query("content://mms-sms/canonical-addresses".toUri(), arrayOf("_id", "address"), selection, null, null)?.use { c ->
                val idIdx = c.getColumnIndex("_id")
                val addrIdx = c.getColumnIndex("address")
                while (c.moveToNext()) {
                    addrMap[c.getString(idIdx)] = c.getString(addrIdx)
                }
            }
        } catch (e: Exception) {
            Log.e("SMSBlocker", "Error fetching addresses", e)
        }
    }

    // Scan Telephony.Sms to discover sent-only or unlisted threads and ensure latest message date & snippet are accurate
    try {
        val smsUri = Telephony.Sms.CONTENT_URI
        val smsProjection = arrayOf(
            Telephony.Sms.THREAD_ID,
            Telephony.Sms.ADDRESS,
            Telephony.Sms.BODY,
            Telephony.Sms.DATE,
            Telephony.Sms.READ
        )
        contentResolver.query(smsUri, smsProjection, null, null, "date DESC LIMIT 500")?.use { c ->
            val tidIdx = c.getColumnIndex(Telephony.Sms.THREAD_ID)
            val addrIdx = c.getColumnIndex(Telephony.Sms.ADDRESS)
            val bodyIdx = c.getColumnIndex(Telephony.Sms.BODY)
            val dateIdx = c.getColumnIndex(Telephony.Sms.DATE)
            val readIdx = c.getColumnIndex(Telephony.Sms.READ)

            while (c.moveToNext()) {
                val threadId = c.getString(tidIdx) ?: continue
                val address = c.getString(addrIdx) ?: ""
                val body = c.getString(bodyIdx) ?: ""
                var date = c.getLong(dateIdx)
                if (date < 10000000000L) date *= 1000
                val read = c.getInt(readIdx) == 1

                val existing = baseThreadsMap[threadId]
                if (existing != null) {
                    val newDate = maxOf(existing.date, date)
                    val newSnippet = if (date >= existing.date && body.isNotBlank()) body else existing.snippet.ifBlank { body }
                    val resolvedAddr = if (existing.address.isBlank() || existing.address == "Unknown" || (existing.address.all { it.isDigit() } && existing.address.length < 5)) address.ifBlank { existing.address } else existing.address
                    baseThreadsMap[threadId] = existing.copy(
                        date = newDate,
                        snippet = newSnippet,
                        address = resolvedAddr
                    )
                } else {
                    if (threadId.isNotBlank()) {
                        baseThreadsMap[threadId] = MessageThread(
                            threadId = threadId,
                            address = address,
                            contactName = null,
                            snippet = body,
                            date = date,
                            read = read,
                            isSpam = false,
                            isArchived = false
                        )
                    }
                }
            }
        }
    } catch (e: Exception) {
        Log.e("SMSBlocker", "Error scanning SMS table for missing/sent threads", e)
    }

    return@withContext baseThreadsMap.values.map { thread ->
        val resolvedAddr = if (addrMap.containsKey(thread.address)) {
            addrMap[thread.address] ?: thread.address
        } else {
            thread.address
        }
        val addr = resolvedAddr.ifBlank { "Unknown" }
        val normalized = addr.replace(Regex("[^0-9+]"), "")
        thread.copy(
            address = addr,
            contactName = contactCache[normalized]
        )
    }.sortedByDescending { it.date }
}

private suspend fun resolveMissingSnippets(context: Context, threads: List<MessageThread>): List<MessageThread> = withContext(Dispatchers.IO) {
    val contentResolver = context.contentResolver
    return@withContext kotlinx.coroutines.coroutineScope {
        threads.map { thread ->
            async {
                val snippet = thread.snippet.ifBlank { fetchFallbackSnippet(contentResolver, thread.threadId) }
                val (latestDate, latestAddr) = fetchLatestMessageInfo(contentResolver, thread.threadId)
                val newDate = if (latestDate > 0L) maxOf(thread.date, latestDate) else thread.date
                val newAddr = if (thread.address == "Unknown" || thread.address.isBlank()) (latestAddr ?: thread.address) else thread.address
                thread.copy(
                    snippet = snippet,
                    date = newDate,
                    address = newAddr
                )
            }
        }.awaitAll()
    }
}

private fun fetchLatestMessageInfo(contentResolver: ContentResolver, threadId: String): Pair<Long, String?> {
    var maxDate = 0L
    var foundAddress: String? = null
    try {
        contentResolver.query(
            Telephony.Sms.CONTENT_URI,
            arrayOf(Telephony.Sms.DATE, Telephony.Sms.ADDRESS),
            "${Telephony.Sms.THREAD_ID} = ?",
            arrayOf(threadId),
            "date DESC LIMIT 1"
        )?.use { c ->
            if (c.moveToFirst()) {
                var d = c.getLong(0)
                if (d < 10000000000L) d *= 1000
                maxDate = d
                foundAddress = c.getString(1)
            }
        }
        contentResolver.query(
            Telephony.Mms.CONTENT_URI,
            arrayOf(Telephony.Mms.DATE),
            "thread_id = ?",
            arrayOf(threadId),
            "date DESC LIMIT 1"
        )?.use { c ->
            if (c.moveToFirst()) {
                val d = c.getLong(0) * 1000
                maxDate = maxOf(maxDate, d)
            }
        }
    } catch (_: Exception) {}
    return Pair(maxDate, foundAddress)
}

private fun fetchFallbackSnippet(contentResolver: ContentResolver, threadId: String): String {
    try {
        val smsCursor = contentResolver.query(
            Telephony.Sms.CONTENT_URI,
            arrayOf(Telephony.Sms.BODY, Telephony.Sms.DATE),
            "${Telephony.Sms.THREAD_ID} = ?",
            arrayOf(threadId),
            "date DESC LIMIT 1"
        )
        var smsBody = ""
        var smsDate = 0L
        smsCursor?.use {
            if (it.moveToFirst()) {
                smsBody = it.getString(0) ?: ""
                smsDate = it.getLong(1)
            }
        }

        val mmsCursor = contentResolver.query(
            Telephony.Mms.CONTENT_URI,
            arrayOf(Telephony.Mms._ID, Telephony.Mms.DATE),
            "${Telephony.Mms.THREAD_ID} = ?",
            arrayOf(threadId),
            "date DESC LIMIT 1"
        )
        var mmsId: String? = null
        var mmsDate = 0L
        mmsCursor?.use {
            if (it.moveToFirst()) {
                mmsId = it.getString(0)
                mmsDate = it.getLong(1) * 1000
            }
        }

        return if (mmsId != null && mmsDate > smsDate) {
            val data = fetchMmsData(contentResolver, mmsId)
            if (data.text.isNotBlank()) data.text 
            else if (data.imageUri != null) {
                if (data.isVideo) "Video message" else "Multimedia message"
            } 
            else smsBody
        } else {
            smsBody
        }
    } catch (_: Exception) {
        return ""
    }
}

private suspend fun resolveThreadDetails(context: Context, threads: List<MessageThread>): List<MessageThread> = withContext(Dispatchers.IO) {
    val contentResolver = context.contentResolver
    val uniqueAddresses = threads.map { it.address }.filter { it != "Unknown" }.distinct()
    
    // 1. Bulk resolve contact names
    val contactMap = mutableMapOf<String, String>()
    if (uniqueAddresses.isNotEmpty()) {
        val contactUri = ContactsContract.CommonDataKinds.Phone.CONTENT_URI
        val projection = arrayOf(ContactsContract.CommonDataKinds.Phone.NUMBER, ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
        
        // Optimize: Use IN selection to avoid querying entire contact database
        val selection = if (uniqueAddresses.size <= 50) {
            val placeholders = uniqueAddresses.indices.joinToString(",") { "?" }
            "${ContactsContract.CommonDataKinds.Phone.NUMBER} IN ($placeholders)"
        } else null
        val selectionArgs = if (uniqueAddresses.size <= 50) uniqueAddresses.toTypedArray() else null

        try {
            contentResolver.query(contactUri, projection, selection, selectionArgs, null)?.use { cursor ->
                val numIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                val nameIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
                while (cursor.moveToNext()) {
                    val number = cursor.getString(numIdx)?.replace(Regex("[^0-9+]"), "") ?: continue
                    val name = cursor.getString(nameIdx) ?: continue
                    contactMap[number] = name
                }
            }
        } catch (e: Exception) {
            Log.e("SMSBlocker", "Error fetching contacts bulk", e)
        }

        // Also ensure the 20 most recent chats are cached regardless of whether they have a contact name
        threads.take(20).forEach { thread ->
            val normalized = thread.address.replace(Regex("[^0-9+]"), "")
            if (normalized.isNotBlank() && !contactMap.containsKey(normalized)) {
                val existingCached = context.getSharedPreferences("contact_names", Context.MODE_PRIVATE).getString(normalized, null)
                contactMap[normalized] = existingCached ?: thread.address
            }
        }

        // Update persistent cache
        context.getSharedPreferences("contact_names", Context.MODE_PRIVATE).edit {
            contactMap.forEach { (num, name) -> putString(num, name) }
        }
    }

    // 2. Resolve blocked numbers (Only if we are the default app or have system access)
    val blockedNumbers = mutableSetOf<String>()
    if (Telephony.Sms.getDefaultSmsPackage(context) == context.packageName) {
        try {
            contentResolver.query(android.provider.BlockedNumberContract.BlockedNumbers.CONTENT_URI, arrayOf(android.provider.BlockedNumberContract.BlockedNumbers.COLUMN_ORIGINAL_NUMBER), null, null, null)?.use { cursor ->
                val numIdx = cursor.getColumnIndex(android.provider.BlockedNumberContract.BlockedNumbers.COLUMN_ORIGINAL_NUMBER)
                while (cursor.moveToNext()) {
                    cursor.getString(numIdx)?.let { blockedNumbers.add(it.replace(Regex("[^0-9+]"), "")) }
                }
            }
        } catch (e: Exception) {
            Log.e("SMSBlocker", "Error fetching blocked numbers", e)
        }
    } else {
        Log.d("SMSBlocker", "Not default app: Skipping BlockedNumberContract query")
    }

    // 3. Resolve missing snippets and apply names/spam status
    threads.map { thread ->
        val normalized = thread.address.replace(Regex("[^0-9+]"), "")
        val name = contactMap[normalized] ?: fetchContactName(contentResolver, thread.address)
        val isBlocked = blockedNumbers.contains(normalized)
        thread.copy(contactName = name, isSpam = thread.isSpam || isBlocked)
    }
}

private fun isImagePart(ct: String?, cl: String?, name: String?, fn: String?): Boolean {
    if (ct != null) {
        val lowerCt = ct.lowercase()
        if (lowerCt.startsWith("image/") || lowerCt.contains("image/")) return true
    }
    val names = listOfNotNull(cl, name, fn)
    return names.any { n ->
        val lower = n.lowercase()
        lower.endsWith(".jpg") || lower.endsWith(".jpeg") || lower.endsWith(".png") ||
        lower.endsWith(".gif") || lower.endsWith(".webp") || lower.endsWith(".heic") ||
        lower.endsWith(".heif") || lower.endsWith(".bmp") || lower.contains("image") || lower.startsWith("img_")
    }
}

private fun isVideoPart(ct: String?, cl: String?, name: String?, fn: String?): Boolean {
    if (ct != null) {
        val lowerCt = ct.lowercase()
        if (lowerCt.startsWith("video/") || lowerCt.contains("video/")) return true
    }
    val names = listOfNotNull(cl, name, fn)
    return names.any { n ->
        val lower = n.lowercase()
        lower.endsWith(".mp4") || lower.endsWith(".3gp") || lower.endsWith(".mkv") ||
        lower.endsWith(".webm") || lower.endsWith(".avi") || lower.endsWith(".mov") || lower.contains("video")
    }
}

private fun isTextPart(ct: String?): Boolean {
    if (ct == null) return false
    val lowerCt = ct.lowercase()
    return lowerCt == "text/plain" || lowerCt.startsWith("text/") || lowerCt.contains("text/plain")
}

private fun fetchMmsDataBulk(contentResolver: ContentResolver, mmsIds: List<String>): Map<String, MmsData> {
    if (mmsIds.isEmpty()) return emptyMap()
    val resultMap = mutableMapOf<String, MmsData>()
    val projection = arrayOf("mid", "ct", "text", "_id", "cl", "name", "fn")
    val uri = "content://mms/part".toUri()

    mmsIds.chunked(100).forEach { chunk ->
        val sanitizedIds = chunk.mapNotNull { id -> id.filter { c -> c.isDigit() }.ifBlank { null } }
        if (sanitizedIds.isEmpty()) return@forEach
        val selection = "mid IN (${sanitizedIds.joinToString(",")})"
        try {
            contentResolver.query(uri, projection, selection, null, null)?.use { cursor ->
                val midIdx = cursor.getColumnIndex("mid")
                val ctIdx = cursor.getColumnIndex("ct")
                val textIdx = cursor.getColumnIndex("text")
                val idIdx = cursor.getColumnIndex("_id")
                val clIdx = cursor.getColumnIndex("cl")
                val nameIdx = cursor.getColumnIndex("name")
                val fnIdx = cursor.getColumnIndex("fn")
                if (midIdx == -1) return@use

                while (cursor.moveToNext()) {
                    val mid = cursor.getString(midIdx) ?: continue
                    val ct = if (ctIdx != -1) cursor.getString(ctIdx) else null
                    val cl = if (clIdx != -1) cursor.getString(clIdx) else null
                    val name = if (nameIdx != -1) cursor.getString(nameIdx) else null
                    val fn = if (fnIdx != -1) cursor.getString(fnIdx) else null

                    val existing = resultMap[mid] ?: MmsData("", null, false)

                    var text = existing.text
                    var imageUri = existing.imageUri
                    var isVideo = existing.isVideo

                    if (isTextPart(ct)) {
                        if (textIdx != -1) text += (cursor.getString(textIdx) ?: "")
                    } else if (isImagePart(ct, cl, name, fn) || isVideoPart(ct, cl, name, fn)) {
                        if (idIdx != -1) {
                            val partId = cursor.getString(idIdx)
                            if (!partId.isNullOrBlank()) {
                                imageUri = "content://mms/part/$partId".toUri()
                                isVideo = isVideoPart(ct, cl, name, fn)
                            }
                        }
                    }
                    resultMap[mid] = MmsData(text, imageUri, isVideo)
                }
            }
        } catch (e: Exception) {
            Log.e("SMSBlocker", "Error fetching MMS data bulk", e)
        }
    }
    return resultMap
}

private suspend fun fetchMessagesForThread(context: Context, threadId: String, limit: Int? = null): List<ChatMessage> = withContext(Dispatchers.IO) {
    val contentResolver = context.contentResolver
    val selectionArgs = arrayOf(threadId)
    val sortOrder = if (limit != null && limit > 0) "date DESC LIMIT $limit" else null

    kotlinx.coroutines.coroutineScope {
        val smsDeferred = async {
            val smsMessages = mutableListOf<ChatMessage>()
            try {
                val smsUri = Telephony.Sms.CONTENT_URI
                val smsProjection = arrayOf(Telephony.Sms._ID, Telephony.Sms.BODY, Telephony.Sms.DATE, Telephony.Sms.TYPE)
                val smsSelection = "${Telephony.Sms.THREAD_ID} = ?"
                
                contentResolver.query(smsUri, smsProjection, smsSelection, selectionArgs, sortOrder)?.use { cursor ->
                    val idIdx = cursor.getColumnIndex(Telephony.Sms._ID)
                    val bodyIdx = cursor.getColumnIndex(Telephony.Sms.BODY)
                    val dateIdx = cursor.getColumnIndex(Telephony.Sms.DATE)
                    val typeIdx = cursor.getColumnIndex(Telephony.Sms.TYPE)
                    
                    while (cursor.moveToNext()) {
                        if (idIdx != -1 && bodyIdx != -1 && dateIdx != -1 && typeIdx != -1) {
                            smsMessages.add(ChatMessage(
                                id = "sms_${cursor.getString(idIdx)}",
                                body = cursor.getString(bodyIdx) ?: "",
                                date = cursor.getLong(dateIdx),
                                isMe = cursor.getInt(typeIdx) == Telephony.Sms.MESSAGE_TYPE_SENT
                            ))
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e("SMSBlocker", "Error fetching SMS for thread $threadId", e)
            }
            smsMessages
        }

        val mmsDeferred = async {
            val mmsMessages = mutableListOf<ChatMessage>()
            try {
                val mmsUri = Telephony.Mms.CONTENT_URI
                val mmsProjection = arrayOf(Telephony.Mms._ID, Telephony.Mms.DATE, Telephony.Mms.MESSAGE_BOX, Telephony.Mms.SUBJECT)
                val mmsSelection = "thread_id = ?"
                
                val mmsMetaList = mutableListOf<Triple<String, Long, Pair<Boolean, String>>>()
                contentResolver.query(mmsUri, mmsProjection, mmsSelection, selectionArgs, sortOrder)?.use { cursor ->
                    val idIdx = cursor.getColumnIndex(Telephony.Mms._ID)
                    val dateIdx = cursor.getColumnIndex(Telephony.Mms.DATE)
                    val boxIdx = cursor.getColumnIndex(Telephony.Mms.MESSAGE_BOX)
                    val subIdx = cursor.getColumnIndex(Telephony.Mms.SUBJECT)
                    
                    while (cursor.moveToNext()) {
                        if (idIdx != -1 && dateIdx != -1 && boxIdx != -1) {
                            val mmsId = cursor.getString(idIdx)
                            val date = cursor.getLong(dateIdx) * 1000 
                            val isMe = cursor.getInt(boxIdx) == Telephony.Mms.MESSAGE_BOX_SENT
                            val subject = if (subIdx != -1) cursor.getString(subIdx) ?: "" else ""
                            mmsMetaList.add(Triple(mmsId, date, Pair(isMe, subject)))
                        }
                    }
                }

                if (mmsMetaList.isNotEmpty()) {
                    val mmsIds = mmsMetaList.map { it.first }
                    val mmsDataMap = fetchMmsDataBulk(contentResolver, mmsIds)
                    for ((mmsId, date, isMeAndSub) in mmsMetaList) {
                        val (isMe, subject) = isMeAndSub
                        val mmsData = mmsDataMap[mmsId] ?: MmsData("", null, false)
                        val bodyText = mmsData.text.ifBlank { subject }
                        
                        if (bodyText.isNotBlank() || mmsData.imageUri != null) {
                            mmsMessages.add(ChatMessage(
                                id = "mms_$mmsId",
                                body = bodyText,
                                date = date,
                                isMe = isMe,
                                imageUri = mmsData.imageUri,
                                isVideo = mmsData.isVideo
                            ))
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e("SMSBlocker", "Error fetching MMS for thread $threadId", e)
            }
            mmsMessages
        }

        val allMessages = smsDeferred.await() + mmsDeferred.await()
        val processed = processReactions(allMessages.sortedBy { it.date })
        val localMap = getLocalReactions(context, threadId)
        processed.map { message ->
            if (localMap.containsKey(message.id)) {
                val localMyList = localMap[message.id] ?: emptyList()
                message.copy(reactions = localMyList)
            } else {
                message
            }
        }
    }
}

private const val ZW_MARKER = "\u200B\u200C"
private const val ZW_0 = "\u200B"
private const val ZW_1 = "\u200C"

fun encodeHiddenTimestamp(timestamp: Long): String {
    val binary = java.lang.Long.toBinaryString(timestamp)
    val encoded = binary.map { if (it == '0') ZW_0 else ZW_1 }.joinToString("")
    return "$ZW_MARKER$encoded$ZW_MARKER"
}

fun extractHiddenTimestamp(text: String): Long? {
    val startIdx = text.indexOf(ZW_MARKER)
    if (startIdx == -1) return null
    val endIdx = text.indexOf(ZW_MARKER, startIdx + ZW_MARKER.length)
    if (endIdx == -1) return null
    val encoded = text.substring(startIdx + ZW_MARKER.length, endIdx)
    val binary = encoded.mapNotNull {
        when (it) {
            '\u200B' -> '0'
            '\u200C' -> '1'
            else -> null
        }
    }.joinToString("")
    return binary.toLongOrNull(2)
}

fun stripHiddenTags(text: String): String {
    val startIdx = text.indexOf(ZW_MARKER)
    if (startIdx == -1) return text
    val endIdx = text.indexOf(ZW_MARKER, startIdx + ZW_MARKER.length)
    if (endIdx == -1) return text.replace(ZW_MARKER, "")
    val prefix = text.substring(0, startIdx)
    val suffix = text.substring(endIdx + ZW_MARKER.length)
    return prefix + suffix
}

private data class ParsedReaction(
    val emoji: String,
    val snippet: String,
    val isRemoval: Boolean,
    val targetTimestamp: Long? = null
)

private val REACTION_MAP = mapOf(
    "liked" to "👍",
    "like" to "👍",
    "loved" to "❤️",
    "love" to "❤️",
    "heart" to "❤️",
    "disliked" to "👎",
    "dislike" to "👎",
    "laughed at" to "😂",
    "laughed" to "😂",
    "laugh" to "😂",
    "emphasized" to "‼️",
    "exclamation" to "‼️",
    "exclamation mark" to "‼️",
    "questioned" to "❓",
    "question" to "❓",
    "question mark" to "❓",
    "sad" to "😢",
    "cried" to "😢",
    "surprised" to "😮",
    "wowed" to "😮",
    "gasp" to "😮",
    "angry" to "😡",
    "mad" to "😡"
)

private fun cleanSnippet(raw: String): String {
    var s = raw.trim()
    val quoteChars = setOf('“', '”', '"', '\'', '‘', '’', '«', '»', '„')
    while (s.isNotEmpty() && s.first() in quoteChars) {
        s = s.substring(1).trim()
    }
    while (s.isNotEmpty() && (s.last() in quoteChars || s.last() == '.')) {
        s = s.substring(0, s.length - 1).trim()
    }
    return s
}

private fun parseReaction(body: String): ParsedReaction? {
    val hiddenTimestamp = extractHiddenTimestamp(body)
    val cleanBody = stripHiddenTags(body).trim()
    if (cleanBody.isBlank()) return null

    // 1. Check Removal Patterns
    val removalRegex = Regex("^Removed\\s+(?:a\\s+|an\\s+)?(.+?)\\s+(?:from|to)\\s+(.*)$", RegexOption.IGNORE_CASE)
    val removalMatch = removalRegex.find(cleanBody)
    if (removalMatch != null) {
        val rawEmojiOrWord = removalMatch.groupValues[1].trim()
        val rawSnippet = removalMatch.groupValues[2].trim()
        val emoji = REACTION_MAP[rawEmojiOrWord.lowercase()] ?: rawEmojiOrWord
        val snippet = cleanSnippet(rawSnippet)
        if (snippet.isNotBlank()) {
            return ParsedReaction(emoji = emoji, snippet = snippet, isRemoval = true, targetTimestamp = hiddenTimestamp)
        }
    }

    // 2. Check "Reacted [with] <emoji/word> to/from <snippet>"
    val reactedWithEmojiRegex = Regex("^Reacted\\s+(?:with\\s+)?(\\S+)\\s+(?:to|from)\\s+(.*)$", RegexOption.IGNORE_CASE)
    val reactedMatch = reactedWithEmojiRegex.find(cleanBody)
    if (reactedMatch != null) {
        val rawEmojiOrWord = reactedMatch.groupValues[1].trim()
        val rawSnippet = reactedMatch.groupValues[2].trim()
        val emoji = REACTION_MAP[rawEmojiOrWord.lowercase()] ?: rawEmojiOrWord
        val snippet = cleanSnippet(rawSnippet)
        if (snippet.isNotBlank()) {
            return ParsedReaction(emoji = emoji, snippet = snippet, isRemoval = false, targetTimestamp = hiddenTimestamp)
        }
    }

    // 3. Check "Reacted to/from <snippet>"
    val reactedGenericRegex = Regex("^Reacted\\s+(?:to|from)\\s+(.*)$", RegexOption.IGNORE_CASE)
    val reactedGenericMatch = reactedGenericRegex.find(cleanBody)
    if (reactedGenericMatch != null) {
        val rawSnippet = reactedGenericMatch.groupValues[1].trim()
        val snippet = cleanSnippet(rawSnippet)
        if (snippet.isNotBlank()) {
            return ParsedReaction(emoji = "👍", snippet = snippet, isRemoval = false, targetTimestamp = hiddenTimestamp)
        }
    }

    // 4. Check Verb-first patterns (iOS Tapbacks): "Liked “Hello”", "Loved an image"
    val verbRegex = Regex("^(Liked|Loved|Disliked|Laughed at|Emphasized|Questioned)\\s+(.*)$", RegexOption.IGNORE_CASE)
    val verbMatch = verbRegex.find(cleanBody)
    if (verbMatch != null) {
        val verb = verbMatch.groupValues[1].trim()
        val rawSnippet = verbMatch.groupValues[2].trim()
        val hasQuotes = rawSnippet.startsWith("“") || rawSnippet.startsWith("\"") || 
                        rawSnippet.startsWith("'") || rawSnippet.startsWith("‘") || 
                        rawSnippet.startsWith("«") || rawSnippet.startsWith("„")
        val lowerRaw = rawSnippet.lowercase()
        val isMediaDescriptor = lowerRaw.contains("image") || lowerRaw.contains("photo") || 
                                lowerRaw.contains("picture") || lowerRaw.contains("video") || 
                                lowerRaw.contains("attachment") || lowerRaw.contains("media")
        if (hasQuotes || isMediaDescriptor) {
            val emoji = REACTION_MAP[verb.lowercase()] ?: "👍"
            val snippet = cleanSnippet(rawSnippet)
            if (snippet.isNotBlank()) {
                return ParsedReaction(emoji = emoji, snippet = snippet, isRemoval = false, targetTimestamp = hiddenTimestamp)
            }
        }
    }

    // 5. Check "<emoji> to <snippet>" (e.g. "👍 to “Hello”")
    val emojiToRegex = Regex("^(\\S+)\\s+to\\s+(.*)$", RegexOption.IGNORE_CASE)
    val emojiToMatch = emojiToRegex.find(cleanBody)
    if (emojiToMatch != null) {
        val rawEmoji = emojiToMatch.groupValues[1].trim()
        val rawSnippet = emojiToMatch.groupValues[2].trim()
        val isKnownWord = REACTION_MAP.containsKey(rawEmoji.lowercase())
        val isEmojiSymbol = rawEmoji.any { Character.getType(it) == Character.OTHER_SYMBOL.toInt() || Character.getType(it) == Character.SURROGATE.toInt() } || isKnownWord
        if (isEmojiSymbol) {
            val emoji = REACTION_MAP[rawEmoji.lowercase()] ?: rawEmoji
            val snippet = cleanSnippet(rawSnippet)
            if (snippet.isNotBlank()) {
                return ParsedReaction(emoji = emoji, snippet = snippet, isRemoval = false, targetTimestamp = hiddenTimestamp)
            }
        }
    }

    return null
}

private fun normalizeText(text: String): String {
    val n = text.lowercase().replace(Regex("[^\\p{L}\\p{N}]"), "")
    return n.ifBlank { text.trim().lowercase() }
}

private fun isTargetMatch(target: ChatMessage, snippet: String): Boolean {
    val lowerSnippet = snippet.lowercase()
    val isImageReq = lowerSnippet == "an image" || lowerSnippet == "a photo" || 
                     lowerSnippet == "a picture" || lowerSnippet == "a video" || 
                     lowerSnippet == "an attachment" || lowerSnippet == "a media" || 
                     lowerSnippet.contains("image") || lowerSnippet.contains("photo")

    if (isImageReq) {
        if (target.imageUri != null) return true
        val targetBody = target.body.lowercase()
        if (targetBody.isBlank() || targetBody == "multimedia message" || 
            targetBody.contains("image") || targetBody.contains("photo") || 
            targetBody.contains("picture") || targetBody.contains("video") || 
            targetBody.contains("attachment")) {
            return true
        }
    }

    val normSnippet = normalizeText(snippet)
    val normTarget = normalizeText(target.body)

    if (normSnippet.isBlank() || normTarget.isBlank()) return false

    if (normTarget.contains(normSnippet) || normSnippet.contains(normTarget)) {
        return true
    }

    if (normSnippet.length >= 3 && (normTarget.startsWith(normSnippet) || normSnippet.startsWith(normTarget))) {
        return true
    }

    return false
}

private fun processReactions(messages: List<ChatMessage>): List<ChatMessage> {
    val reactionMessages = mutableSetOf<String>()
    val resultMessages = messages.map { it.copy() }.toMutableList()
    val reactionMap = mutableMapOf<String, Pair<MutableList<String>, MutableList<String>>>()

    for (i in messages.indices) {
        val msg = messages[i]
        val parsed = parseReaction(msg.body) ?: continue

        var bestTargetIndex = -1

        // 1. First priority: Exact match by hidden target timestamp tag
        if (parsed.targetTimestamp != null) {
            val targetTime = parsed.targetTimestamp
            for (j in messages.indices) {
                if (i == j) continue
                val candidate = messages[j]
                if (abs(candidate.date - targetTime) <= 3000) {
                    bestTargetIndex = j
                    break
                }
            }
        }

        // 2. Second priority: Snippet matching (for external devices without hidden tag)
        if (bestTargetIndex == -1) {
            val startIdx = maxOf(0, i - 200)
            val endIdx = minOf(messages.size - 1, i + 50)

            // Search backwards from reaction position to find candidate closest in time prior to reaction
            for (j in i - 1 downTo 0) {
                if (j < startIdx) break
                val target = messages[j]
                if (isTargetMatch(target, parsed.snippet)) {
                    bestTargetIndex = j
                    break
                }
            }

            // If backward search didn't find a match, search forward up to endIdx
            if (bestTargetIndex == -1) {
                for (j in i + 1..endIdx) {
                    val target = messages[j]
                    if (isTargetMatch(target, parsed.snippet)) {
                        bestTargetIndex = j
                        break
                    }
                }
            }
        }

        if (bestTargetIndex != -1) {
            val target = resultMessages[bestTargetIndex]
            val (myList, theirList) = reactionMap.getOrPut(target.id) {
                Pair(mutableListOf(), mutableListOf())
            }

            val targetList = if (msg.isMe) myList else theirList

            if (parsed.isRemoval) {
                if (parsed.emoji.equals("reaction", ignoreCase = true)) {
                    targetList.clear()
                } else {
                    targetList.remove(parsed.emoji)
                }
            } else {
                if (!targetList.contains(parsed.emoji)) {
                    targetList.add(parsed.emoji)
                }
            }

            reactionMessages.add(msg.id)
        }
    }

    return resultMessages.filter { it.id !in reactionMessages }.map { message ->
        val (myList, theirList) = reactionMap[message.id] ?: Pair(emptyList<String>(), emptyList<String>())
        val combined = (theirList + myList).distinct()
        message.copy(reactions = combined)
    }
}

private fun fetchMmsData(contentResolver: ContentResolver, mmsId: String): MmsData {
    val selection = "mid = ?"
    val selectionArgs = arrayOf(mmsId)
    val uri = "content://mms/part".toUri()
    val projection = arrayOf("ct", "text", "_id", "cl", "name", "fn")
    var text = ""
    var imageUri: Uri? = null
    var isVideo = false
    
    try {
        contentResolver.query(uri, projection, selection, selectionArgs, null)?.use { cursor ->
            val ctIdx = cursor.getColumnIndex("ct")
            val textIdx = cursor.getColumnIndex("text")
            val idIdx = cursor.getColumnIndex("_id")
            val clIdx = cursor.getColumnIndex("cl")
            val nameIdx = cursor.getColumnIndex("name")
            val fnIdx = cursor.getColumnIndex("fn")
            
            while (cursor.moveToNext()) {
                val ct = if (ctIdx != -1) cursor.getString(ctIdx) else null
                val cl = if (clIdx != -1) cursor.getString(clIdx) else null
                val name = if (nameIdx != -1) cursor.getString(nameIdx) else null
                val fn = if (fnIdx != -1) cursor.getString(fnIdx) else null

                if (isTextPart(ct)) {
                    if (textIdx != -1) text += (cursor.getString(textIdx) ?: "")
                } else if (isImagePart(ct, cl, name, fn) || isVideoPart(ct, cl, name, fn)) {
                    if (idIdx != -1) {
                        val partId = cursor.getString(idIdx)
                        if (!partId.isNullOrBlank()) {
                            imageUri = "content://mms/part/$partId".toUri()
                            isVideo = isVideoPart(ct, cl, name, fn)
                        }
                    }
                }
            }
        }
    } catch (e: Exception) {
        Log.e("SMSBlocker", "Error fetching MMS data for part $mmsId", e)
    }
    return MmsData(text, imageUri, isVideo)
}

private suspend fun markThreadAsRead(context: Context, threadId: String) = withContext(Dispatchers.IO) {
    lastSelfWriteTime = System.currentTimeMillis()
    val isDefault = Telephony.Sms.getDefaultSmsPackage(context) == context.packageName
    if (!isDefault) {
        Log.w("SMSBlocker", "Not default SMS app: markThreadAsRead will likely be ignored by the system.")
    }

    try {
        val values = android.content.ContentValues().apply {
            put("read", 1)
            put("seen", 1)
        }
        
        val contentResolver = context.contentResolver
        val selection = "thread_id = ?"
        val selectionArgs = arrayOf(threadId)

        // 1. Mark SMS as read and seen
        contentResolver.update(Telephony.Sms.CONTENT_URI, values, selection, selectionArgs)
        
        // 2. Mark MMS as read and seen
        val mmsUri = "content://mms/".toUri()
        contentResolver.update(mmsUri, values, selection, selectionArgs)
        
        // 3. Update the conversation thread itself
        val threadUri = "content://mms-sms/conversations/$threadId".toUri()
        contentResolver.update(threadUri, values, null, null)
        
        Log.d("SMSBlocker", "Thread $threadId marked as read (Success: $isDefault)")
    } catch (e: Exception) {
        Log.e("SMSBlocker", "Failed to mark thread as read", e)
    }
}

private suspend fun markThreadAsUnread(context: Context, threadId: String) = withContext(Dispatchers.IO) {
    lastSelfWriteTime = System.currentTimeMillis()
    val isDefault = Telephony.Sms.getDefaultSmsPackage(context) == context.packageName
    if (!isDefault) {
        Log.w("SMSBlocker", "Not default SMS app: markThreadAsUnread will likely be ignored by the system.")
    }

    try {
        val values = android.content.ContentValues().apply {
            put("read", 0)
            put("seen", 0)
        }
        
        val contentResolver = context.contentResolver
        val selection = "thread_id = ?"
        val selectionArgs = arrayOf(threadId)

        // 1. Mark SMS as unread
        contentResolver.update(Telephony.Sms.CONTENT_URI, values, selection, selectionArgs)
        
        // 2. Mark MMS as unread
        val mmsUri = "content://mms/".toUri()
        contentResolver.update(mmsUri, values, selection, selectionArgs)
        
        // 3. Update the conversation thread itself
        val threadUri = "content://mms-sms/conversations/$threadId".toUri()
        contentResolver.update(threadUri, values, null, null)
        
        Log.d("SMSBlocker", "Thread $threadId marked as unread (Success: $isDefault)")
    } catch (e: Exception) {
        Log.e("SMSBlocker", "Failed to mark thread as unread", e)
    }
}

private suspend fun markAllThreadsAsRead(context: Context) = withContext(Dispatchers.IO) {
    lastSelfWriteTime = System.currentTimeMillis()
    val isDefault = Telephony.Sms.getDefaultSmsPackage(context) == context.packageName
    if (!isDefault) {
        Log.w("SMSBlocker", "Not default SMS app: markAllThreadsAsRead will likely be ignored by the system.")
    }

    try {
        val values = android.content.ContentValues().apply {
            put("read", 1)
            put("seen", 1)
        }
        
        val contentResolver = context.contentResolver

        // 1. Mark SMS as read and seen
        contentResolver.update(Telephony.Sms.CONTENT_URI, values, "read = 0 OR seen = 0", null)
        
        // 2. Mark MMS as read and seen
        val mmsUri = "content://mms/".toUri()
        contentResolver.update(mmsUri, values, "read = 0 OR seen = 0", null)
        
        // 3. Update the conversation threads
        val threadUri = "content://mms-sms/conversations".toUri()
        contentResolver.update(threadUri, values, null, null)
        
        Log.d("SMSBlocker", "All threads marked as read (Success: $isDefault)")
    } catch (e: Exception) {
        Log.e("SMSBlocker", "Failed to mark all threads as read", e)
    }
}

private suspend fun deleteThread(
    context: Context, 
    threadId: String, 
    address: String? = null, 
    isAutoDelete: Boolean = false
) = withContext(Dispatchers.IO) {
    lastSelfWriteTime = System.currentTimeMillis()
    val isDefault = Telephony.Sms.getDefaultSmsPackage(context) == context.packageName
    if (!isDefault) {
        if (!isAutoDelete) {
            withContext(Dispatchers.Main) {
                Toast.makeText(context, "Please set SMS Blocker as default to delete messages", Toast.LENGTH_LONG).show()
            }
        }
        Log.w("SMSBlocker", "Not default SMS app: deleteThread will likely fail.")
        return@withContext
    }

    try {
        val contentResolver = context.contentResolver
        val spamTimestampPrefs = context.getSharedPreferences("spam_timestamps", Context.MODE_PRIVATE)
        spamTimestampPrefs.edit { remove(threadId) }
        clearLocalReactions(context, threadId)
        
        var effectiveThreadId = threadId
        if ((effectiveThreadId == "-1" || effectiveThreadId.isBlank()) && !address.isNullOrBlank()) {
            val resolvedId = fetchThreadIdByAddress(context, address)
            if (resolvedId != null) {
                effectiveThreadId = resolvedId
                spamTimestampPrefs.edit { remove(effectiveThreadId) }
                clearLocalReactions(context, effectiveThreadId)
            }
        }

        var totalDeleted = 0

        // 1. Delete conversation entry via MmsSmsProvider
        if (effectiveThreadId != "-1" && effectiveThreadId.isNotBlank()) {
            val urisToTry = listOf(
                "content://mms-sms/conversations/$effectiveThreadId".toUri(),
                Uri.withAppendedPath(Telephony.Threads.CONTENT_URI, effectiveThreadId)
            ).distinct()

            for (uri in urisToTry) {
                try {
                    val count = contentResolver.delete(uri, null, null)
                    if (count > 0) {
                        totalDeleted += count
                        Log.d("SMSBlocker", "Deleted conversation from $uri: $count")
                    }
                } catch (e: Exception) {
                    Log.w("SMSBlocker", "Failed deleting from $uri: ${e.message}")
                }
            }

            // 2. Explicitly delete messages by thread_id from SMS & MMS tables
            try {
                val smsCount = contentResolver.delete(
                    Telephony.Sms.CONTENT_URI,
                    "${Telephony.Sms.THREAD_ID} = ?",
                    arrayOf(effectiveThreadId)
                )
                totalDeleted += smsCount
                Log.d("SMSBlocker", "Deleted SMS by thread_id: $smsCount")
            } catch (e: Exception) {
                Log.w("SMSBlocker", "Failed deleting SMS by thread_id: ${e.message}")
            }

            try {
                val mmsCount = contentResolver.delete(
                    Telephony.Mms.CONTENT_URI,
                    "thread_id = ?",
                    arrayOf(effectiveThreadId)
                )
                totalDeleted += mmsCount
                Log.d("SMSBlocker", "Deleted MMS by thread_id: $mmsCount")
            } catch (e: Exception) {
                Log.w("SMSBlocker", "Failed deleting MMS by thread_id: ${e.message}")
            }
        }

        // 3. Fallback: Delete messages by address if provided
        if (!address.isNullOrBlank() && address != "Unknown") {
            val rawAddress = address.trim()
            val normalizedAddress = rawAddress.replace(Regex("[^0-9+]"), "")

            val addressesToTarget = mutableSetOf(rawAddress)
            if (normalizedAddress.isNotBlank()) {
                addressesToTarget.add(normalizedAddress)
            }

            for (addr in addressesToTarget) {
                try {
                    val smsCount = contentResolver.delete(
                        Telephony.Sms.CONTENT_URI,
                        "${Telephony.Sms.ADDRESS} = ?",
                        arrayOf(addr)
                    )
                    totalDeleted += smsCount
                    if (smsCount > 0) {
                        Log.d("SMSBlocker", "Deleted SMS by address ($addr): $smsCount")
                    }
                } catch (e: Exception) {
                    Log.w("SMSBlocker", "Failed deleting SMS by address ($addr): ${e.message}")
                }
            }
        }

        try {
            contentResolver.notifyChange(Telephony.Sms.CONTENT_URI, null)
            contentResolver.notifyChange("content://mms-sms/conversations/".toUri(), null)
        } catch (_: Exception) {}

        Log.d("SMSBlocker", "deleteThread total rows deleted for threadId=$threadId address=$address: $totalDeleted")
        
    } catch (e: Exception) {
        Log.e("SMSBlocker", "Failed to delete thread", e)
        if (!isAutoDelete) {
            withContext(Dispatchers.Main) {
                Toast.makeText(context, "Error deleting: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}

private suspend fun fetchThreadIdByAddress(context: Context, address: String): String? = withContext(Dispatchers.IO) {
    if (address.isBlank()) return@withContext null
    
    val contentResolver = context.contentResolver

    // 1. Search in SMS table - most reliable for finding threads with actual messages
    try {
        val uri = Telephony.Sms.CONTENT_URI
        val projection = arrayOf(Telephony.Sms.THREAD_ID)
        val selection = "${Telephony.Sms.ADDRESS} = ?"
        
        // Try exact match
        contentResolver.query(uri, projection, selection, arrayOf(address), "date DESC LIMIT 1")?.use { cursor ->
            if (cursor.moveToFirst()) return@withContext cursor.getString(0)
        }
        
        // Try normalized match
        val normalized = address.replace(Regex("[^0-9+]"), "")
        if (normalized != address) {
            contentResolver.query(uri, projection, selection, arrayOf(normalized), "date DESC LIMIT 1")?.use { cursor ->
                if (cursor.moveToFirst()) return@withContext cursor.getString(0)
            }
        }
    } catch (e: Exception) {
        Log.d("SMSBlocker", "SMS table lookup failed: ${e.message}")
    }

    // 2. Use Telephony.Threads helper as a fallback
    try {
        val threadId = Telephony.Threads.getOrCreateThreadId(context, address)
        return@withContext threadId.toString()
    } catch (e: Exception) {
        Log.e("SMSBlocker", "Telephony.Threads lookup failed for $address", e)
    }

    null
}

private suspend fun sendMessage(context: Context, address: String, body: String, threadId: String?) = withContext(Dispatchers.IO) {
    lastSelfWriteTime = System.currentTimeMillis()
    try {
        val smsManager = context.getSystemService(SmsManager::class.java)
        val parts = smsManager.divideMessage(body)
        if (parts.size > 1) {
            smsManager.sendMultipartTextMessage(address, null, parts, null, null)
        } else {
            smsManager.sendTextMessage(address, null, body, null, null)
        }
        
        val values = android.content.ContentValues().apply {
            put(Telephony.Sms.ADDRESS, address)
            put(Telephony.Sms.BODY, body)
            if (threadId != null && threadId != "-1") put(Telephony.Sms.THREAD_ID, threadId)
            put(Telephony.Sms.TYPE, Telephony.Sms.MESSAGE_TYPE_SENT)
            put(Telephony.Sms.DATE, System.currentTimeMillis())
        }
        context.contentResolver.insert(Telephony.Sms.Sent.CONTENT_URI, values)
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

private val bitmapCache = object : android.util.LruCache<String, Bitmap>(
    (Runtime.getRuntime().maxMemory() / 1024 / 4).toInt().coerceAtLeast(1024 * 32)
) {
    override fun sizeOf(key: String, value: Bitmap): Int {
        return value.byteCount / 1024
    }
}

@Composable
fun rememberMmsImage(uri: Uri?, maxDimension: Int = 640): Any? {
    val context = LocalContext.current
    if (uri == null) return null

    val cacheKey = "${uri}_$maxDimension"
    val cached = remember(cacheKey) { bitmapCache.get(cacheKey) }
    var imageModel by remember(cacheKey) { mutableStateOf<Any?>(cached) }

    LaunchedEffect(cacheKey) {
        if (cached == null) {
            withContext(Dispatchers.IO) {
                val decoded = decodeBitmapFromUri(context, uri, maxDimension)
                if (decoded != null) {
                    imageModel = decoded
                }
            }
        }
    }
    return imageModel
}

private fun decodeBitmapFromUri(context: Context, uri: Uri, maxDimension: Int): Bitmap? {
    val cacheKey = "${uri}_$maxDimension"
    bitmapCache.get(cacheKey)?.let { return it }

    return try {
        val options = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }

        // Pass 1: Decode bounds only and close input stream
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, options)
        }

        if (options.outWidth <= 0 || options.outHeight <= 0) {
            return null
        }

        var sampleSize = 1
        while (options.outWidth / sampleSize > maxDimension || options.outHeight / sampleSize > maxDimension) {
            sampleSize *= 2
        }

        val decodeOptions = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
        }

        // Pass 2: Decode scaled bitmap after first stream has closed
        val bitmap = context.contentResolver.openInputStream(uri)?.use { secondaryStream ->
            BitmapFactory.decodeStream(secondaryStream, null, decodeOptions)
        }

        if (bitmap != null) {
            bitmapCache.put(cacheKey, bitmap)
        }
        bitmap
    } catch (e: Exception) {
        Log.e("SMSBlocker", "Error decoding bitmap from Uri: $uri", e)
        null
    }
}

@Composable
fun rememberVideoThumbnail(uri: Uri?): Bitmap? {
    val context = LocalContext.current
    if (uri == null) return null

    val cacheKey = "video_$uri"
    val cached = remember(cacheKey) { bitmapCache.get(cacheKey) }
    var bitmap by remember(cacheKey) { mutableStateOf<Bitmap?>(cached) }

    LaunchedEffect(cacheKey) {
        if (cached == null) {
            withContext(Dispatchers.IO) {
                var retriever: MediaMetadataRetriever? = null
                try {
                    retriever = MediaMetadataRetriever()
                    retriever.setDataSource(context, uri)
                    val frame = retriever.getFrameAtTime(1000000, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                        ?: retriever.frameAtTime
                    if (frame != null) {
                        bitmapCache.put(cacheKey, frame)
                        bitmap = frame
                    }
                } catch (e: Exception) {
                    Log.e("SMSBlocker", "Failed to extract video thumbnail", e)
                } finally {
                    try { retriever?.release() } catch (_: Exception) {}
                }
            }
        }
    }
    return bitmap
}

fun isVideoUri(context: Context, uri: Uri): Boolean {
    val type = try { context.contentResolver.getType(uri) } catch (_: Exception) { null }
    if (type != null) {
        return type.startsWith("video/")
    }
    val path = uri.toString().lowercase()
    return path.endsWith(".mp4") || path.endsWith(".3gp") || path.endsWith(".mkv") ||
           path.endsWith(".webm") || path.endsWith(".avi") || path.endsWith(".mov")
}

fun openVideo(context: Context, uri: Uri) {
    try {
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "video/*")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(intent)
    } catch (e: Exception) {
        Log.e("SMSBlocker", "Failed to open video", e)
        Toast.makeText(context, "No app found to play video", Toast.LENGTH_SHORT).show()
    }
}

private suspend fun sendMmsMessage(
    context: Context,
    address: String,
    body: String,
    imageUri: Uri,
    threadId: String?
) = withContext(Dispatchers.IO) {
    lastSelfWriteTime = System.currentTimeMillis()
    try {
        val contentResolver = context.contentResolver
        val resolvedThreadId = threadId?.takeIf { it != "-1" } 
            ?: fetchThreadIdByAddress(context, address)
            ?: try { Telephony.Threads.getOrCreateThreadId(context, address).toString() } catch (_: Exception) { "-1" }

        var mimeType = contentResolver.getType(imageUri)
        if (mimeType == null) {
            val uriStr = imageUri.toString().lowercase()
            mimeType = when {
                uriStr.endsWith(".mp4") -> "video/mp4"
                uriStr.endsWith(".3gp") -> "video/3gpp"
                uriStr.endsWith(".mkv") -> "video/x-matroska"
                uriStr.endsWith(".webm") -> "video/webm"
                uriStr.endsWith(".png") -> "image/png"
                uriStr.endsWith(".gif") -> "image/gif"
                else -> if (isVideoUri(context, imageUri)) "video/mp4" else "image/jpeg"
            }
        }

        val mmsValues = android.content.ContentValues().apply {
            if (resolvedThreadId != "-1") {
                put(Telephony.Mms.THREAD_ID, resolvedThreadId)
            }
            put(Telephony.Mms.MESSAGE_BOX, Telephony.Mms.MESSAGE_BOX_SENT)
            put(Telephony.Mms.READ, 1)
            put(Telephony.Mms.DATE, System.currentTimeMillis() / 1000)
            if (body.isNotBlank()) {
                put(Telephony.Mms.SUBJECT, body.take(40))
            }
            put(Telephony.Mms.CONTENT_TYPE, "application/vnd.wap.mms-message")
            put(Telephony.Mms.MMS_VERSION, 0x12)
        }

        val mmsUri = contentResolver.insert(Telephony.Mms.Sent.CONTENT_URI, mmsValues)
        if (mmsUri != null) {
            val mmsId = mmsUri.lastPathSegment ?: ""
            val partUri = "content://mms/$mmsId/part".toUri()

            if (body.isNotBlank()) {
                val textPartValues = android.content.ContentValues().apply {
                    put("mid", mmsId)
                    put("ct", "text/plain")
                    put("text", body)
                }
                contentResolver.insert(partUri, textPartValues)
            }

            val mediaPartValues = android.content.ContentValues().apply {
                put("mid", mmsId)
                put("ct", mimeType)
                put("cl", if (mimeType.startsWith("video/")) "video" else "attachment")
            }
            val insertedPartUri = contentResolver.insert(partUri, mediaPartValues)

            if (insertedPartUri != null) {
                contentResolver.openOutputStream(insertedPartUri)?.use { output ->
                    contentResolver.openInputStream(imageUri)?.use { input ->
                        input.copyTo(output)
                    }
                }
            }

            try {
                val smsManager = context.getSystemService(SmsManager::class.java)
                smsManager?.sendMultimediaMessage(context, mmsUri, null, null, null)
            } catch (e: Exception) {
                Log.w("SMSBlocker", "SmsManager sendMultimediaMessage failed: ${e.message}")
            }
        }
    } catch (e: Exception) {
        Log.e("SMSBlocker", "Failed to send MMS message", e)
    }
}

private fun fetchContactName(contentResolver: ContentResolver, phoneNumber: String): String? {
    if (phoneNumber == "Unknown") return null
    val uri = Uri.withAppendedPath(ContactsContract.PhoneLookup.CONTENT_FILTER_URI, Uri.encode(phoneNumber))
    val projection = arrayOf(ContactsContract.PhoneLookup.DISPLAY_NAME)
    
    return try {
        contentResolver.query(uri, projection, null, null, null)?.use {
            if (it.moveToFirst()) {
                it.getString(it.getColumnIndexOrThrow(ContactsContract.PhoneLookup.DISPLAY_NAME))
            } else null
        }
    } catch (_: Exception) {
        null
    }
}

private suspend fun blockNumber(context: Context, number: String, reportContent: String? = null) = withContext(Dispatchers.IO) {
    lastSelfWriteTime = System.currentTimeMillis()
    val isDefault = Telephony.Sms.getDefaultSmsPackage(context) == context.packageName
    
    // Always track in local manual list
    val current = getManualSpam(context)
    saveManualSpam(context, current + number)

    // Report to carrier shortcode 7726
    reportSpamToCarrier(context, number, reportContent)

    if (!isDefault) {
        withContext(Dispatchers.Main) {
            Toast.makeText(context, "Added to local block list. Set as default to sync with system.", Toast.LENGTH_LONG).show()
        }
        return@withContext
    }

    try {
        val values = android.content.ContentValues().apply {
            put(android.provider.BlockedNumberContract.BlockedNumbers.COLUMN_ORIGINAL_NUMBER, number)
        }
        context.contentResolver.insert(android.provider.BlockedNumberContract.BlockedNumbers.CONTENT_URI, values)
        withContext(Dispatchers.Main) {
            Toast.makeText(context, "Number blocked and reported", Toast.LENGTH_SHORT).show()
        }
    } catch (e: Exception) {
        Log.e("SMSBlocker", "Failed to block number", e)
    }
}

private suspend fun unblockNumber(context: Context, number: String) = withContext(Dispatchers.IO) {
    lastSelfWriteTime = System.currentTimeMillis()
    // Remove from local manual list
    val current = getManualSpam(context)
    saveManualSpam(context, current - number)

    val isDefault = Telephony.Sms.getDefaultSmsPackage(context) == context.packageName
    if (!isDefault) return@withContext

    try {
        val normalized = number.replace(Regex("[^0-9+]"), "")
        val selection = "${android.provider.BlockedNumberContract.BlockedNumbers.COLUMN_ORIGINAL_NUMBER} IN (?, ?)"
        val selectionArgs = arrayOf(number, normalized)
        context.contentResolver.delete(android.provider.BlockedNumberContract.BlockedNumbers.CONTENT_URI, selection, selectionArgs)
        withContext(Dispatchers.Main) {
            Toast.makeText(context, "Number unblocked", Toast.LENGTH_SHORT).show()
        }
    } catch (e: Exception) {
        Log.e("SMSBlocker", "Failed to unblock number", e)
    }
}

private suspend fun markThreadArchived(context: Context, threadId: String, archived: Boolean) = withContext(Dispatchers.IO) {
    lastSelfWriteTime = System.currentTimeMillis()
    val isDefault = Telephony.Sms.getDefaultSmsPackage(context) == context.packageName
    if (!isDefault) {
        withContext(Dispatchers.Main) {
            Toast.makeText(context, "Please set SMS Blocker as default to archive messages", Toast.LENGTH_LONG).show()
        }
        Log.w("SMSBlocker", "Not default SMS app: markThreadArchived will likely be ignored by the system.")
    }

    val contentResolver = context.contentResolver
    val values = android.content.ContentValues().apply {
        put("archived", if (archived) 1 else 0)
        // Set type to 2 (Archived) or 0 (Default) to help external apps recognize the status
        put("type", if (archived) 2 else 0)
    }
    
    val threadUris = listOf(
        "content://mms-sms/conversations/$threadId".toUri(),
        "content://sms/conversations/$threadId".toUri(),
        Uri.withAppendedPath(Telephony.Threads.CONTENT_URI, threadId)
    )
    
    for (uri in threadUris) {
        try {
            contentResolver.update(uri, values, null, null)
        } catch (_: Exception) {}
    }

    // Also update the 'archived' flag on individual messages, which some providers use to derive thread status
    try {
        val msgValues = android.content.ContentValues().apply {
            put("archived", if (archived) 1 else 0)
        }
        contentResolver.update(Telephony.Sms.CONTENT_URI, msgValues, "${Telephony.Sms.THREAD_ID} = ?", arrayOf(threadId))
        contentResolver.update("content://mms/".toUri(),
            msgValues, "thread_id = ?", arrayOf(threadId))
    } catch (_: Exception) {}

    contentResolver.notifyChange(Telephony.Sms.CONTENT_URI, null)
    contentResolver.notifyChange("content://mms-sms/conversations/".toUri(), null)
}

private data class MatchedThreadDetail(
    val threadId: String,
    val address: String,
    val matchedKeyword: String,
    val snippet: String
)

private data class ScanReportResult(
    val totalMessagesScanned: Int,
    val totalThreadsScanned: Int,
    val matchedThreadsCount: Int,
    val matchedDetails: List<MatchedThreadDetail>
)

private suspend fun scanAndApplyBlockingRules(context: Context): ScanReportResult = withContext(Dispatchers.IO) {
    val keywords = getBlockerKeywords(context)
    if (keywords.isEmpty()) {
        return@withContext ScanReportResult(0, 0, 0, emptyList())
    }

    val spamTimestampPrefs = context.getSharedPreferences("spam_timestamps", Context.MODE_PRIVATE)
    val existingSpamThreadIds = spamTimestampPrefs.all.keys.toSet()
    val manualSpamAddresses = getManualSpam(context)
    val normalizedManualSpam = manualSpamAddresses.map { it.replace(Regex("[^0-9+]"), "") }.filter { it.isNotEmpty() }.toSet()

    fun isAlreadySpam(threadId: String, address: String): Boolean {
        if (threadId in existingSpamThreadIds) return true
        if (address in manualSpamAddresses) return true
        val norm = address.replace(Regex("[^0-9+]"), "")
        return norm.isNotEmpty() && norm in normalizedManualSpam
    }

    val contentResolver = context.contentResolver
    var totalMessagesScanned = 0
    val threadIdsSeen = mutableSetOf<String>()
    val matchedThreadMap = mutableMapOf<String, MatchedThreadDetail>()

    // 1. Scan SMS messages
    try {
        val smsUri = Telephony.Sms.CONTENT_URI
        val projection = arrayOf(Telephony.Sms.THREAD_ID, Telephony.Sms.ADDRESS, Telephony.Sms.BODY)
        
        contentResolver.query(smsUri, projection, null, null, null)?.use { cursor ->
            val threadIdIdx = cursor.getColumnIndex(Telephony.Sms.THREAD_ID)
            val addressIdx = cursor.getColumnIndex(Telephony.Sms.ADDRESS)
            val bodyIdx = cursor.getColumnIndex(Telephony.Sms.BODY)

            if (threadIdIdx == -1) return@use

            while (cursor.moveToNext()) {
                val threadId = cursor.getString(threadIdIdx) ?: continue
                val address = if (addressIdx != -1) cursor.getString(addressIdx) ?: "Unknown" else "Unknown"

                if (isAlreadySpam(threadId, address)) continue

                totalMessagesScanned++
                val body = if (bodyIdx != -1) cursor.getString(bodyIdx) ?: "" else ""

                threadIdsSeen.add(threadId)

                if (!matchedThreadMap.containsKey(threadId)) {
                    val matchedKeyword = findSpamKeyword(body, keywords)
                    if (matchedKeyword != null) {
                        matchedThreadMap[threadId] = MatchedThreadDetail(
                            threadId = threadId,
                            address = address,
                            matchedKeyword = matchedKeyword,
                            snippet = if (body.length > 80) body.take(80) + "..." else body
                        )
                    }
                }
            }
        }
    } catch (e: Exception) {
        Log.e("SMSBlocker", "Error scanning SMS messages", e)
    }

    // 2. Scan conversation snippets
    try {
        val conversationsUri = "content://mms-sms/conversations?simple=true".toUri()
        val projection = arrayOf("_id", "snippet", "recipient_ids", "type")
        contentResolver.query(conversationsUri, projection, null, null, null)?.use { cursor ->
            val idIdx = cursor.getColumnIndex("_id")
            val snippetIdx = cursor.getColumnIndex("snippet")
            val recipientIdsIdx = cursor.getColumnIndex("recipient_ids")
            val typeIdx = cursor.getColumnIndex("type")

            if (idIdx == -1) return@use

            while (cursor.moveToNext()) {
                val threadId = cursor.getString(idIdx) ?: continue
                val recipientIds = if (recipientIdsIdx != -1) cursor.getString(recipientIdsIdx) ?: "" else ""
                val address = if (recipientIds.isNotBlank()) "Recipient ID $recipientIds" else "Unknown"

                val type = if (typeIdx != -1) cursor.getInt(typeIdx) else 0
                val isDbSpam = type == 4

                if (isDbSpam || isAlreadySpam(threadId, address)) continue

                val snippet = if (snippetIdx != -1) cursor.getString(snippetIdx) ?: "" else ""
                threadIdsSeen.add(threadId)

                if (!matchedThreadMap.containsKey(threadId) && snippet.isNotBlank()) {
                    val matchedKeyword = findSpamKeyword(snippet, keywords)
                    if (matchedKeyword != null) {
                        matchedThreadMap[threadId] = MatchedThreadDetail(
                            threadId = threadId,
                            address = address,
                            matchedKeyword = matchedKeyword,
                            snippet = if (snippet.length > 80) snippet.take(80) + "..." else snippet
                        )
                    }
                }
            }
        }
    } catch (e: Exception) {
        Log.e("SMSBlocker", "Error scanning conversations", e)
    }

    // 3. Apply blocking rules to matched threads
    val matchedList = matchedThreadMap.values.toList()
    val manualSpamCurrent = getManualSpam(context).toMutableSet()

    for (matched in matchedList) {
        markThreadAsSpam(context, matched.threadId, true, showToast = false)
        if (matched.address.isNotBlank() && matched.address != "Unknown" && !matched.address.startsWith("Recipient ID")) {
            manualSpamCurrent.add(matched.address)
        }
    }
    if (matchedList.isNotEmpty()) {
        saveManualSpam(context, manualSpamCurrent)
        context.getSharedPreferences("threads_cache", Context.MODE_PRIVATE).edit { clear() }
    }

    ScanReportResult(
        totalMessagesScanned = totalMessagesScanned,
        totalThreadsScanned = threadIdsSeen.size,
        matchedThreadsCount = matchedList.size,
        matchedDetails = matchedList
    )
}

private suspend fun markThreadAsSpam(context: Context, threadId: String, isSpam: Boolean, showToast: Boolean = true) = withContext(Dispatchers.IO) {
    lastSelfWriteTime = System.currentTimeMillis()
    val prefs = context.getSharedPreferences("spam_timestamps", Context.MODE_PRIVATE)
    prefs.edit {
        if (isSpam) {
            if (!prefs.contains(threadId)) putLong(threadId, System.currentTimeMillis())
        } else {
            remove(threadId)
        }
    }

    val isDefault = Telephony.Sms.getDefaultSmsPackage(context) == context.packageName
    if (!isDefault && showToast) {
        withContext(Dispatchers.Main) {
            Toast.makeText(context, "Please set SMS Blocker as default to mark as spam", Toast.LENGTH_LONG).show()
        }
    }

    val contentResolver = context.contentResolver
    val values = android.content.ContentValues().apply {
        put("archived", if (isSpam) 1 else 0)
        // Some systems use 'type' column to categorize threads
        put("type", if (isSpam) 4 else 0)
    }
    
    // Attempt multiple URIs to ensure compatibility across different Android versions/vendors
    val uris = listOf(
        "content://mms-sms/conversations/$threadId".toUri(),
        "content://sms/conversations/$threadId".toUri()
    )

    for (uri in uris) {
        try {
            contentResolver.update(uri, values, null, null)
        } catch (_: Exception) {}
    }

    try {
        val msgValues = android.content.ContentValues().apply {
            put("archived", if (isSpam) 1 else 0)
        }
        contentResolver.update(Telephony.Sms.CONTENT_URI, msgValues, "thread_id = ?", arrayOf(threadId))
    } catch (_: Exception) {}

    contentResolver.notifyChange(Telephony.Sms.CONTENT_URI, null)
}

@Composable
fun FullScreenImage(uri: Uri, onDismiss: () -> Unit) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color.Black.copy(alpha = 0.9f)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        scale = (scale * zoom).coerceIn(1f, 5f)
                        if (scale > 1f) {
                            offset += pan
                        } else {
                            offset = Offset.Zero
                        }
                    }
                }
                .clickable(
                    enabled = scale == 1f,
                    onClick = onDismiss
                ),
            contentAlignment = Alignment.Center
        ) {
            val imageModel = rememberMmsImage(uri, maxDimension = 3072)
            if (imageModel is Bitmap) {
                Image(
                    bitmap = imageModel.asImageBitmap(),
                    contentDescription = "Full Screen Image",
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer(
                            scaleX = scale,
                            scaleY = scale,
                            translationX = offset.x,
                            translationY = offset.y
                        ),
                    contentScale = ContentScale.Fit
                )
            } else {
                CircularProgressIndicator(color = Color.White)
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(16.dp)
            ) {
                Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
            }
        }
    }
}
