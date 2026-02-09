package com.example.posedetection.presentation.poseselection

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.posedetection.R
import com.example.posedetection.data.model.DifficultyLevel
import com.example.posedetection.data.model.Pose
import com.example.posedetection.databinding.ItemPoseBinding

class PoseAdapter(
    private val onPoseClick: (Pose) -> Unit
) : ListAdapter<Pose, PoseAdapter.PoseViewHolder>(PoseDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PoseViewHolder {
        val binding = ItemPoseBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return PoseViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PoseViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class PoseViewHolder(
        private val binding: ItemPoseBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(pose: Pose) {
            binding.apply {
                textPoseName.text = pose.name
                textPoseDescription.text = pose.description
                textPoseCategory.text = pose.category.name.lowercase().replaceFirstChar { it.uppercase() }

                // Set difficulty color
                val difficultyColor = when (pose.difficulty) {
                    DifficultyLevel.BEGINNER -> R.color.difficulty_beginner
                    DifficultyLevel.INTERMEDIATE -> R.color.difficulty_intermediate
                    DifficultyLevel.ADVANCED -> R.color.difficulty_advanced
                }
                textPoseDifficulty.text = pose.difficulty.name
                textPoseDifficulty.setTextColor(root.context.getColor(difficultyColor))

                textPoseDuration.text = "${pose.duration}s"

                root.setOnClickListener {
                    onPoseClick(pose)
                }

                // Highlight if selected
                root.isSelected = pose.isSelected
            }
        }
    }

    private class PoseDiffCallback : DiffUtil.ItemCallback<Pose>() {
        override fun areItemsTheSame(oldItem: Pose, newItem: Pose): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Pose, newItem: Pose): Boolean {
            return oldItem == newItem
        }
    }
}
