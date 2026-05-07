package com.example.kazilink.data

import androidx.lifecycle.ViewModel
import com.example.kazilink.models.Message
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class MessageViewModel : ViewModel() {
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val database: FirebaseDatabase = FirebaseDatabase.getInstance("https://kazilink-b216c-default-rtdb.firebaseio.com/")
    
    private val _messages = MutableStateFlow<List<Message>>(emptyList())
    val messages: StateFlow<List<Message>> = _messages

    private val _conversations = MutableStateFlow<List<Pair<String, Message>>>(emptyList())
    val conversations: StateFlow<List<Pair<String, Message>>> = _conversations

    private var messagesListener: ValueEventListener? = null
    private var conversationsListener: ValueEventListener? = null

    fun sendMessage(receiverId: String, text: String, onResult: (Boolean) -> Unit) {
        val senderId = auth.currentUser?.uid ?: return
        val messageId = database.getReference("messages").push().key ?: return
        
        val message = Message(
            id = messageId,
            senderId = senderId,
            receiverId = receiverId,
            text = text,
            timestamp = System.currentTimeMillis()
        )
        
        database.getReference("messages").child(messageId).setValue(message)
            .addOnSuccessListener { onResult(true) }
            .addOnFailureListener { onResult(false) }
    }

    fun deleteMessage(messageId: String, onResult: (Boolean) -> Unit = {}) {
        database.getReference("messages").child(messageId).removeValue()
            .addOnSuccessListener { onResult(true) }
            .addOnFailureListener { onResult(false) }
    }

    fun deleteConversation(otherUserId: String) {
        val currentUserId = auth.currentUser?.uid ?: return
        val ref = database.getReference("messages")
        ref.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                for (child in snapshot.children) {
                    val msg = child.getValue(Message::class.java)
                    if (msg != null) {
                        if ((msg.senderId == currentUserId && msg.receiverId == otherUserId) ||
                            (msg.senderId == otherUserId && msg.receiverId == currentUserId)) {
                            child.ref.removeValue()
                        }
                    }
                }
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    fun markAsRead(messageId: String) {
        database.getReference("messages").child(messageId).child("status").setValue("READ")
    }

    fun listenForMessages(otherUserId: String) {
        val currentUserId = auth.currentUser?.uid ?: return
        
        messagesListener?.let { database.getReference("messages").removeEventListener(it) }

        messagesListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val messageList = mutableListOf<Message>()
                for (child in snapshot.children) {
                    val message = child.getValue(Message::class.java)
                    if (message != null) {
                        if ((message.senderId == currentUserId && message.receiverId == otherUserId) ||
                            (message.senderId == otherUserId && message.receiverId == currentUserId)) {
                            messageList.add(message)
                            
                            // Mark incoming messages as READ
                            if (message.receiverId == currentUserId && message.status != "READ") {
                                markAsRead(message.id)
                            }
                        }
                    }
                }
                _messages.value = messageList
            }

            override fun onCancelled(error: DatabaseError) {}
        }
        
        database.getReference("messages")
            .orderByChild("timestamp")
            .addValueEventListener(messagesListener!!)
    }

    fun listenForConversations() {
        val currentUserId = auth.currentUser?.uid ?: return
        
        conversationsListener?.let { database.getReference("messages").removeEventListener(it) }

        conversationsListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val latestMessages = mutableMapOf<String, Message>()
                for (child in snapshot.children) {
                    val msg = child.getValue(Message::class.java)
                    if (msg != null) {
                        val otherId = if (msg.senderId == currentUserId) msg.receiverId 
                                     else if (msg.receiverId == currentUserId) msg.senderId 
                                     else null
                        
                        if (otherId != null) {
                            val existing = latestMessages[otherId]
                            if (existing == null || msg.timestamp > existing.timestamp) {
                                latestMessages[otherId] = msg
                            }
                        }
                    }
                }
                _conversations.value = latestMessages.toList().sortedByDescending { it.second.timestamp }
            }

            override fun onCancelled(error: DatabaseError) {}
        }

        database.getReference("messages").addValueEventListener(conversationsListener!!)
    }

    override fun onCleared() {
        super.onCleared()
        messagesListener?.let { database.getReference("messages").removeEventListener(it) }
        conversationsListener?.let { database.getReference("messages").removeEventListener(it) }
    }
}
