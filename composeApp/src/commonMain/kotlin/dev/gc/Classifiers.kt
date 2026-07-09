package dev.gc

/**
 * Uniform wrapper around the four auto-generated `Gesture*` objects.
 * Each entry captures a display name and delegates prediction to its
 * underlying object, so callers can swap models at runtime without
 * caring about the concrete type.
 *
 * All four models share the same `featureNames` and `labels`, guaranteed
 * by the auto-algorithm-move installer's schema cross-check.
 */
interface GestureClassifier {
    val name: String
    val featureNames: List<String>
    val labels: List<String>
    fun predictWithProbs(features: DoubleArray): Pair<String, DoubleArray>
}

object Classifiers {
    val MLP: GestureClassifier = object : GestureClassifier {
        override val name = "MLP"
        override val featureNames get() = GestureMLP.featureNames
        override val labels get() = GestureMLP.labels
        override fun predictWithProbs(features: DoubleArray) =
            GestureMLP.predictWithProbs(features)
    }

    val KNN: GestureClassifier = object : GestureClassifier {
        override val name = "kNN"
        override val featureNames get() = GestureKNN.featureNames
        override val labels get() = GestureKNN.labels
        override fun predictWithProbs(features: DoubleArray) =
            GestureKNN.predictWithProbs(features)
    }

    val DecisionTree: GestureClassifier = object : GestureClassifier {
        override val name = "DecisionTree"
        override val featureNames get() = GestureDecisionTree.featureNames
        override val labels get() = GestureDecisionTree.labels
        override fun predictWithProbs(features: DoubleArray) =
            GestureDecisionTree.predictWithProbs(features)
    }

    val RandomForest: GestureClassifier = object : GestureClassifier {
        override val name = "RandomForest"
        override val featureNames get() = GestureRandomForest.featureNames
        override val labels get() = GestureRandomForest.labels
        override fun predictWithProbs(features: DoubleArray) =
            GestureRandomForest.predictWithProbs(features)
    }

    // Ordered by cross-validated accuracy on run 20260708-173358 (MLP best).
    // If a new run reshuffles the ranking, edit here.
    val all: List<GestureClassifier> = listOf(MLP, KNN, DecisionTree, RandomForest)

    val default: GestureClassifier = MLP

    fun byName(name: String): GestureClassifier =
        all.firstOrNull { it.name == name } ?: default
}
