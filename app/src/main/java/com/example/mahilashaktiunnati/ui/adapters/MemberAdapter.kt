package com.example.mahilashaktiunnati.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.mahilashaktiunnati.data.model.Member
import com.example.mahilashaktiunnati.databinding.ItemMemberBinding
import com.example.mahilashaktiunnati.utils.ImageConverter

class MemberAdapter(private val onItemClick: (Member) -> Unit) :
    ListAdapter<Member, MemberAdapter.MemberViewHolder>(MemberDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MemberViewHolder {
        val binding = ItemMemberBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MemberViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MemberViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class MemberViewHolder(private val binding: ItemMemberBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(member: Member) {
            binding.tvName.text = member.name
            binding.tvVillage.text = member.village
            member.photo?.let {
                binding.ivPhoto.setImageBitmap(ImageConverter.byteArrayToBitmap(it))
            }
            binding.root.setOnClickListener { onItemClick(member) }
        }
    }

    class MemberDiffCallback : DiffUtil.ItemCallback<Member>() {
        override fun areItemsTheSame(oldItem: Member, newItem: Member) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Member, newItem: Member) = oldItem == newItem
    }
}
