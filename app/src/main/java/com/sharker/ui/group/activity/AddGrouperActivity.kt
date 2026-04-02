package com.sharker.ui.group.activity

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.ContactsContract
import android.view.KeyEvent
import android.view.inputmethod.EditorInfo
import android.widget.TextView
import android.widget.TextView.OnEditorActionListener
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.common.anko.corner
import com.common.anko.onClick
import com.common.view.Toasty
import com.sharker.bean.group.GroupMember
import com.sharker.databinding.ActivityAddGrouperBinding
import com.sharker.util.NumberUtils
import com.sharker.util.immersive
import com.sharker.viewmodel.GroupContactViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel
import splitties.dimensions.dp

class AddGrouperActivity : AppCompatActivity(), OnEditorActionListener {
    private val binding by lazy { ActivityAddGrouperBinding.inflate(layoutInflater) }
    private val viewModel by viewModel<GroupContactViewModel>()
    private var members: MutableList<GroupMember> = mutableListOf()
    private var backAfterSave = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        immersive(darkMode = true)
        val groupId = intent.getIntExtra("groupId", 0)
        getMembers()?.let {  members.addAll(it)}
        binding.topBar.setNavigationOnClickListener {
            @Suppress("DEPRECATION")
            onBackPressed()
        }
        binding.saveAdd.corner = dp(23F)

        binding.save.onClick = {
            backAfterSave = true
            search()
        }
        binding.saveAdd.onClick = {
            backAfterSave = false
            search()
        }
        binding.et.setOnEditorActionListener(this)
        viewModel.userResult.observe(this) { result ->
            result.doOnSuccessWithValue { data ->
                viewModel.groupJoin(groupId, data.userTel)
            }
            result.doOnFailure { _, s -> Toasty.error(this, String.format("！%s", s)).show() }
        }
        viewModel.joinsResult.observe(this) { result ->
            result.doOnSuccessWithValue { data ->
                members.add(data)
                Toasty.success(this, result.msg ?: "添加成功").show()
                if (backAfterSave) {
                    @Suppress("DEPRECATION")
                    onBackPressed()
                }
            }
            result.doOnFailure { _, s -> Toasty.error(this, String.format("！%s", s)).show() }
        }
        binding.contact.onClick = { getContact.launch(null) }
    }

    @Suppress("DEPRECATION")
    private fun getMembers(): List<GroupMember>? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent?.getParcelableArrayListExtra("members", GroupMember::class.java)
        } else {
            intent?.getParcelableArrayListExtra("members")
        }
    }

    private val getContact = registerForActivityResult(ActivityResultContracts.PickContact()) { result ->
        result?.let {
            val cursor1 = contentResolver?.query(it, null, null, null, null)
            if (cursor1?.moveToFirst() == true) {
                //get contact detail
                val contactIdCI = cursor1.getColumnIndex(ContactsContract.Contacts._ID)
                val contactId = cursor1.getString(contactIdCI)
                val resultCI = cursor1.getColumnIndex(ContactsContract.Contacts.HAS_PHONE_NUMBER)
                val resultHold = cursor1.getString(resultCI).toInt()
                //check if contact has a phone number
                if (resultHold == 1) {
                    val cursor2 = contentResolver.query(
                        ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                        null,
                        ContactsContract.CommonDataKinds.Phone.CONTACT_ID + " = " + contactId,
                        null,
                        null
                    )
                    //a contact may have multiple phone numbers
                    //  while (cursor2?.moveToNext() == true) {
                    if (cursor2?.moveToNext() == true) {
                        val phoneNumCI = cursor2.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                        val phoneNum = cursor2.getString(phoneNumCI)
                        binding.et.setText(phoneNum.replace(" ", ""))
                        search()
                    }
                    cursor2?.close()
                }
                cursor1.close()
            }
        }
    }

    override fun onEditorAction(p0: TextView?, actionId: Int, p2: KeyEvent?): Boolean {
        return if (actionId == EditorInfo.IME_ACTION_DONE) {
            search()
            true
        } else false
    }

    private fun search() {
        val text = binding.et.text.toString().trim()
        if (NumberUtils.isPhone(text)) {
            if (members.any { it.groupMemberTel == text }) {
                Toasty.error(this, "搜索目标已加入小组").show()
            }else {
                viewModel.getUserData(text)
            }
        } else {
            Toasty.error(this, "手机号格式错误").show()
        }
    }

    @Suppress("DEPRECATION")
    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        setResult(RESULT_OK, null)
        super.onBackPressed()
    }

    override fun onDestroy() {
        super.onDestroy()
        getContact.unregister()
    }
}