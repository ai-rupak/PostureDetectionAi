package com.example.posedetection.repository
import com.example.posedetection.data.local.PoseDao
import com.example.posedetection.data.model.*
import kotlinx.coroutines.flow.Flow

class PoseRepositoryImpl(private val poseDao: PoseDao) : PoseRepository {

    override fun getAllPoses(): Flow<List<Pose>> {
        return poseDao.getAllPoses()
    }

    override suspend fun getPoseById(poseId: String): Pose? {
        return poseDao.getPoseById(poseId)
    }

    override fun getPosesByCategory(category: PoseCategory): Flow<List<Pose>> {
        return poseDao.getPosesByCategory(category.name)
    }

    override fun getPosesByDifficulty(difficulty: DifficultyLevel): Flow<List<Pose>> {
        return poseDao.getPosesByDifficulty(difficulty.name)
    }

    override suspend fun insertPose(pose: Pose) {
        poseDao.insertPose(pose)
    }

    override suspend fun insertPoses(poses: List<Pose>) {
        poseDao.insertPoses(poses)
    }

    override suspend fun updatePose(pose: Pose) {
        poseDao.updatePose(pose)
    }

    override suspend fun deletePose(pose: Pose) {
        poseDao.deletePose(pose)
    }

    override suspend fun initializeDefaultPoses() {
        val defaultPoses = createDefaultPoses()
        poseDao.insertPoses(defaultPoses)
    }

    private fun createDefaultPoses(): List<Pose> {
        return listOf(
            // Mountain Pose
            Pose(
                id = "mountain_pose",
                name = "Mountain Pose (Tadasana)",
                description = "A foundational standing pose that improves posture and balance",
                difficulty = DifficultyLevel.BEGINNER,
                category = PoseCategory.STANDING,
                expertKeypoints = createMountainPoseKeypoints(),
                instructions = listOf(
                    "Stand with feet hip-width apart",
                    "Distribute weight evenly across both feet",
                    "Engage thighs and lift kneecaps",
                    "Lengthen spine and relax shoulders",
                    "Arms at sides, palms facing forward"
                ),
                commonMistakes = listOf(
                    "Leaning forward or backward",
                    "Locking knees",
                    "Rounded shoulders",
                    "Uneven weight distribution"
                ),
                benefits = listOf(
                    "Improves posture",
                    "Strengthens thighs and ankles",
                    "Increases body awareness"
                ),
                duration = 30
            ),

            // Warrior I
            Pose(
                id = "warrior_1",
                name = "Warrior I (Virabhadrasana I)",
                description = "A powerful standing pose that builds strength and stability",
                difficulty = DifficultyLevel.INTERMEDIATE,
                category = PoseCategory.STANDING,
                expertKeypoints = createWarrior1Keypoints(),
                instructions = listOf(
                    "Step right foot forward, left foot back at 45° angle",
                    "Bend right knee to 90 degrees",
                    "Square hips forward",
                    "Raise arms overhead, palms facing each other",
                    "Gaze forward or up at hands"
                ),
                commonMistakes = listOf(
                    "Front knee extending past ankle",
                    "Hips not squared forward",
                    "Arched lower back",
                    "Back foot not grounded"
                ),
                benefits = listOf(
                    "Strengthens legs and core",
                    "Opens hips and chest",
                    "Improves balance and focus"
                ),
                duration = 30
            ),

            // Downward Dog
            Pose(
                id = "downward_dog",
                name = "Downward-Facing Dog (Adho Mukha Svanasana)",
                description = "An inverted V-shape pose that stretches and strengthens the entire body",
                difficulty = DifficultyLevel.BEGINNER,
                category = PoseCategory.FLEXIBILITY,
                expertKeypoints = createDownwardDogKeypoints(),
                instructions = listOf(
                    "Start on hands and knees",
                    "Hands shoulder-width apart, fingers spread",
                    "Lift hips up and back, straightening legs",
                    "Press heels toward floor",
                    "Keep spine long, head between arms"
                ),
                commonMistakes = listOf(
                    "Rounded back",
                    "Shoulders hunched near ears",
                    "Hands too close together",
                    "Weight too far forward"
                ),
                benefits = listOf(
                    "Stretches hamstrings and calves",
                    "Strengthens arms and shoulders",
                    "Energizes the body"
                ),
                duration = 45
            ),

            // Plank Pose
            Pose(
                id = "plank_pose",
                name = "Plank Pose (Phalakasana)",
                description = "A core-strengthening pose that builds full-body stability",
                difficulty = DifficultyLevel.BEGINNER,
                category = PoseCategory.STRENGTH,
                expertKeypoints = createPlankPoseKeypoints(),
                instructions = listOf(
                    "Start in push-up position",
                    "Hands directly under shoulders",
                    "Body forms straight line from head to heels",
                    "Engage core and thighs",
                    "Gaze slightly forward"
                ),
                commonMistakes = listOf(
                    "Hips sagging or too high",
                    "Rounded upper back",
                    "Head dropping",
                    "Shoulders not aligned over wrists"
                ),
                benefits = listOf(
                    "Strengthens core muscles",
                    "Improves posture",
                    "Builds arm and shoulder strength"
                ),
                duration = 30
            ),

            // Tree Pose
            Pose(
                id = "tree_pose",
                name = "Tree Pose (Vrksasana)",
                description = "A balancing pose that improves focus and stability",
                difficulty = DifficultyLevel.INTERMEDIATE,
                category = PoseCategory.BALANCE,
                expertKeypoints = createTreePoseKeypoints(),
                instructions = listOf(
                    "Stand on left leg",
                    "Place right foot on inner left thigh or calf (not knee)",
                    "Bring hands to prayer position at chest",
                    "Find a focal point",
                    "Raise arms overhead if balanced"
                ),
                commonMistakes = listOf(
                    "Foot placed on knee joint",
                    "Hips not level",
                    "Leaning to one side",
                    "Holding breath"
                ),
                benefits = listOf(
                    "Improves balance and stability",
                    "Strengthens legs and core",
                    "Enhances focus and concentration"
                ),
                duration = 30
            ),

            // Child's Pose
            Pose(
                id = "childs_pose",
                name = "Child's Pose (Balasana)",
                description = "A resting pose that gently stretches the back and hips",
                difficulty = DifficultyLevel.BEGINNER,
                category = PoseCategory.FLEXIBILITY,
                expertKeypoints = createChildsPoseKeypoints(),
                instructions = listOf(
                    "Kneel on floor with big toes touching",
                    "Sit back on heels",
                    "Fold forward, extending arms in front",
                    "Rest forehead on floor",
                    "Breathe deeply and relax"
                ),
                commonMistakes = listOf(
                    "Hips not resting on heels",
                    "Shoulders tensed",
                    "Forcing the stretch",
                    "Holding breath"
                ),
                benefits = listOf(
                    "Relieves back and neck tension",
                    "Calms the mind",
                    "Gently stretches hips and thighs"
                ),
                duration = 60
            )
        )
    }

    // Expert keypoint definitions for each pose
    private fun createMountainPoseKeypoints(): List<PoseKeypoint> {
        return listOf(
            PoseKeypoint(KeypointType.NOSE, Position3D(0.5f, 0.1f, 0f)),
            PoseKeypoint(KeypointType.LEFT_SHOULDER, Position3D(0.4f, 0.25f, 0f)),
            PoseKeypoint(KeypointType.RIGHT_SHOULDER, Position3D(0.6f, 0.25f, 0f)),
            PoseKeypoint(KeypointType.LEFT_HIP, Position3D(0.45f, 0.5f, 0f)),
            PoseKeypoint(KeypointType.RIGHT_HIP, Position3D(0.55f, 0.5f, 0f)),
            PoseKeypoint(KeypointType.LEFT_KNEE, Position3D(0.45f, 0.7f, 0f)),
            PoseKeypoint(KeypointType.RIGHT_KNEE, Position3D(0.55f, 0.7f, 0f)),
            PoseKeypoint(KeypointType.LEFT_ANKLE, Position3D(0.45f, 0.9f, 0f)),
            PoseKeypoint(KeypointType.RIGHT_ANKLE, Position3D(0.55f, 0.9f, 0f))
        )
    }

    private fun createWarrior1Keypoints(): List<PoseKeypoint> {
        return listOf(
            PoseKeypoint(KeypointType.NOSE, Position3D(0.5f, 0.15f, 0f)),
            PoseKeypoint(KeypointType.LEFT_SHOULDER, Position3D(0.4f, 0.3f, 0f)),
            PoseKeypoint(KeypointType.RIGHT_SHOULDER, Position3D(0.6f, 0.3f, 0f)),
            PoseKeypoint(KeypointType.LEFT_ELBOW, Position3D(0.35f, 0.2f, 0f)),
            PoseKeypoint(KeypointType.RIGHT_ELBOW, Position3D(0.65f, 0.2f, 0f)),
            PoseKeypoint(KeypointType.LEFT_WRIST, Position3D(0.35f, 0.1f, 0f)),
            PoseKeypoint(KeypointType.RIGHT_WRIST, Position3D(0.65f, 0.1f, 0f)),
            PoseKeypoint(KeypointType.LEFT_HIP, Position3D(0.45f, 0.5f, 0f)),
            PoseKeypoint(KeypointType.RIGHT_HIP, Position3D(0.55f, 0.5f, 0f)),
            PoseKeypoint(KeypointType.LEFT_KNEE, Position3D(0.4f, 0.65f, 0f)),
            PoseKeypoint(KeypointType.RIGHT_KNEE, Position3D(0.6f, 0.75f, 0f))
        )
    }

    private fun createDownwardDogKeypoints(): List<PoseKeypoint> {
        return listOf(
            PoseKeypoint(KeypointType.NOSE, Position3D(0.5f, 0.4f, 0f)),
            PoseKeypoint(KeypointType.LEFT_SHOULDER, Position3D(0.4f, 0.35f, 0f)),
            PoseKeypoint(KeypointType.RIGHT_SHOULDER, Position3D(0.6f, 0.35f, 0f)),
            PoseKeypoint(KeypointType.LEFT_WRIST, Position3D(0.3f, 0.6f, 0f)),
            PoseKeypoint(KeypointType.RIGHT_WRIST, Position3D(0.7f, 0.6f, 0f)),
            PoseKeypoint(KeypointType.LEFT_HIP, Position3D(0.45f, 0.25f, 0f)),
            PoseKeypoint(KeypointType.RIGHT_HIP, Position3D(0.55f, 0.25f, 0f)),
            PoseKeypoint(KeypointType.LEFT_ANKLE, Position3D(0.4f, 0.7f, 0f)),
            PoseKeypoint(KeypointType.RIGHT_ANKLE, Position3D(0.6f, 0.7f, 0f))
        )
    }

    private fun createPlankPoseKeypoints(): List<PoseKeypoint> {
        return listOf(
            PoseKeypoint(KeypointType.NOSE, Position3D(0.5f, 0.3f, 0f)),
            PoseKeypoint(KeypointType.LEFT_SHOULDER, Position3D(0.4f, 0.35f, 0f)),
            PoseKeypoint(KeypointType.RIGHT_SHOULDER, Position3D(0.6f, 0.35f, 0f)),
            PoseKeypoint(KeypointType.LEFT_WRIST, Position3D(0.4f, 0.5f, 0f)),
            PoseKeypoint(KeypointType.RIGHT_WRIST, Position3D(0.6f, 0.5f, 0f)),
            PoseKeypoint(KeypointType.LEFT_HIP, Position3D(0.45f, 0.4f, 0f)),
            PoseKeypoint(KeypointType.RIGHT_HIP, Position3D(0.55f, 0.4f, 0f)),
            PoseKeypoint(KeypointType.LEFT_ANKLE, Position3D(0.45f, 0.65f, 0f)),
            PoseKeypoint(KeypointType.RIGHT_ANKLE, Position3D(0.55f, 0.65f, 0f))
        )
    }

    private fun createTreePoseKeypoints(): List<PoseKeypoint> {
        return listOf(
            PoseKeypoint(KeypointType.NOSE, Position3D(0.5f, 0.1f, 0f)),
            PoseKeypoint(KeypointType.LEFT_SHOULDER, Position3D(0.4f, 0.25f, 0f)),
            PoseKeypoint(KeypointType.RIGHT_SHOULDER, Position3D(0.6f, 0.25f, 0f)),
            PoseKeypoint(KeypointType.LEFT_HIP, Position3D(0.45f, 0.5f, 0f)),
            PoseKeypoint(KeypointType.RIGHT_HIP, Position3D(0.55f, 0.5f, 0f)),
            PoseKeypoint(KeypointType.LEFT_KNEE, Position3D(0.45f, 0.7f, 0f)),
            PoseKeypoint(KeypointType.RIGHT_KNEE, Position3D(0.6f, 0.55f, 0f)),
            PoseKeypoint(KeypointType.LEFT_ANKLE, Position3D(0.45f, 0.9f, 0f))
        )
    }

    private fun createChildsPoseKeypoints(): List<PoseKeypoint> {
        return listOf(
            PoseKeypoint(KeypointType.NOSE, Position3D(0.5f, 0.7f, 0f)),
            PoseKeypoint(KeypointType.LEFT_SHOULDER, Position3D(0.4f, 0.6f, 0f)),
            PoseKeypoint(KeypointType.RIGHT_SHOULDER, Position3D(0.6f, 0.6f, 0f)),
            PoseKeypoint(KeypointType.LEFT_WRIST, Position3D(0.3f, 0.75f, 0f)),
            PoseKeypoint(KeypointType.RIGHT_WRIST, Position3D(0.7f, 0.75f, 0f)),
            PoseKeypoint(KeypointType.LEFT_HIP, Position3D(0.45f, 0.5f, 0f)),
            PoseKeypoint(KeypointType.RIGHT_HIP, Position3D(0.55f, 0.5f, 0f))
        )
    }
}