package com.example.baitapcuoiky.ui.admin

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.baitapcuoiky.R
import com.example.baitapcuoiky.databinding.ActivityAdminCustomersBinding
import com.example.baitapcuoiky.viewmodel.UserViewModel

data class CustomerModel(
    val email: String,
    val name: String,
    val contact: String,
    val goal: String,
    val isBlocked: Boolean
)

class CustomerAdapter(
    private val customers: List<CustomerModel>,
    private val onItemClick: (CustomerModel) -> Unit
) : RecyclerView.Adapter<CustomerAdapter.CustomerViewHolder>() {

    class CustomerViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvCustomerName)
        val tvEmail: TextView = view.findViewById(R.id.tvCustomerEmail)
        val tvGoal: TextView = view.findViewById(R.id.tvCustomerGoal)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CustomerViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_admin_customer, parent, false)
        return CustomerViewHolder(view)
    }

    override fun onBindViewHolder(holder: CustomerViewHolder, position: Int) {
        val customer = customers[position]
        holder.tvName.text = if (customer.isBlocked) "${customer.name} (Đã khóa)" else customer.name
        holder.tvEmail.text = customer.contact
        holder.tvGoal.text = customer.goal

        holder.itemView.setOnClickListener {
            onItemClick(customer)
        }
    }

    override fun getItemCount() = customers.size
}

class AdminCustomersActivity : AppCompatActivity() {

    private var _binding: ActivityAdminCustomersBinding? = null
    private val binding get() = _binding!!
    private val userViewModel: UserViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityAdminCustomersBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbarCustomers)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbarCustomers.setNavigationOnClickListener { finish() }

        binding.recyclerViewCustomers.layoutManager = LinearLayoutManager(this)
        userViewModel.customers.observe(this) { users ->
            val customers = users.map { user ->
                CustomerModel(
                    email = user.email,
                    name = user.name,
                    contact = "${user.email} • ${user.phone}",
                    goal = "Mục tiêu: ${user.goal}",
                    isBlocked = user.isBlocked
                )
            }
            binding.recyclerViewCustomers.adapter = CustomerAdapter(customers) { customer ->
                val intent = Intent(this, AdminUserDetailActivity::class.java).apply {
                    putExtra("USER_EMAIL", customer.email)
                    putExtra("USER_NAME", customer.name)
                    putExtra("USER_CONTACT", customer.contact)
                    putExtra("USER_GOAL", customer.goal)
                    putExtra("USER_BLOCKED", customer.isBlocked)
                }
                startActivity(intent)
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}
