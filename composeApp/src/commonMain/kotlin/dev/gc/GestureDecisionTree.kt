package dev.gc

/** Auto-generated from a scikit-learn DecisionTree pipeline.
 *  source: DecisionTree.joblib
 *  11 features / 2 classes
 *  Do not edit by hand -- regenerate via the auto-algorithm-move skill.
 */
object GestureDecisionTree {

    val featureNames: List<String> = listOf("length", "disp_total_dx", "disp_total_dy", "disp_max_dx", "disp_max_dy", "convex_orientation", "straightness", "direction_change", "position_begin_x", "position_begin_y", "velocity_peak_position")
    val labels: List<String> = listOf("LEFT_HAND", "RIGHT_HAND")
    private const val N_FEATURES = 11
    private const val N_CLASSES = 2

    private val scalerMean: DoubleArray = doubleArrayOf(0.3122257088811652, -0.00578265724321556, 0.003519979687660013, 0.21670067017409095, 0.1346974201382487, 0.3061955965181772, 0.9608887546447076, 0.22943352542014261, 0.5374034225463385, 0.6622901535893492, 0.3165144787177551)
    private val scalerScale: DoubleArray = doubleArrayOf(0.08660313130004754, 0.25973284143799696, 0.17479805915700808, 0.14734977073298566, 0.11198985380037868, 0.9516996500486619, 0.050421865873777415, 0.4886382817744083, 0.23786703386377622, 0.12190158082421021, 0.272108302083695)

    private fun score(x: DoubleArray): DoubleArray {
    if (x[8] <= -0.7289373576641083) {
                if (x[6] <= 0.7204439342021942) {
                    if (x[5] <= -0.32173553109169006) {
                        return doubleArrayOf(0.2857142857142857, 0.7142857142857143)
                    } else {
                        if (x[4] <= -1.0324861407279968) {
                            if (x[8] <= -1.1943087577819824) {
                                return doubleArrayOf(1.0, 0.0)
                            } else {
                                return doubleArrayOf(0.1111111111111111, 0.8888888888888888)
                            }
                        } else {
                            if (x[0] <= 2.5498950481414795) {
                                if (x[9] <= 1.5298359394073486) {
                                    if (x[4] <= -0.9745922684669495) {
                                        if (x[0] <= 0.0033888183534145355) {
                                            return doubleArrayOf(1.0, 0.0)
                                        } else {
                                            return doubleArrayOf(0.8, 0.2)
                                        }
                                    } else {
                                        if (x[9] <= 1.4015607833862305) {
                                            return doubleArrayOf(1.0, 0.0)
                                        } else {
                                            if (x[3] <= -1.2314926385879517) {
                                                return doubleArrayOf(1.0, 0.0)
                                            } else {
                                                return doubleArrayOf(0.8, 0.2)
                                            }
                                        }
                                    }
                                } else {
                                    return doubleArrayOf(0.8, 0.2)
                                }
                            } else {
                                return doubleArrayOf(0.625, 0.375)
                            }
                        }
                    }
                } else {
                    if (x[8] <= -1.2309110164642334) {
                        return doubleArrayOf(1.0, 0.0)
                    } else {
                        if (x[2] <= 0.04859164543449879) {
                            return doubleArrayOf(0.0, 1.0)
                        } else {
                            return doubleArrayOf(0.5, 0.5)
                        }
                    }
                }
            } else {
                if (x[8] <= 0.8100996613502502) {
                    if (x[1] <= 0.11484536528587341) {
                        if (x[5] <= -0.32173553109169006) {
                            if (x[4] <= 0.6992410719394684) {
                                if (x[0] <= -1.6014187335968018) {
                                    return doubleArrayOf(0.8, 0.2)
                                } else {
                                    return doubleArrayOf(1.0, 0.0)
                                }
                            } else {
                                if (x[1] <= 0.0605735182762146) {
                                    if (x[10] <= 1.9666208624839783) {
                                        if (x[0] <= -0.4059789329767227) {
                                            if (x[8] <= 0.5277396142482758) {
                                                return doubleArrayOf(0.0, 1.0)
                                            } else {
                                                return doubleArrayOf(0.5, 0.5)
                                            }
                                        } else {
                                            return doubleArrayOf(0.0, 1.0)
                                        }
                                    } else {
                                        return doubleArrayOf(0.42857142857142855, 0.5714285714285714)
                                    }
                                } else {
                                    if (x[2] <= -1.4623596668243408) {
                                        return doubleArrayOf(0.14285714285714285, 0.8571428571428571)
                                    } else {
                                        return doubleArrayOf(1.0, 0.0)
                                    }
                                }
                            }
                        } else {
                            return doubleArrayOf(1.0, 0.0)
                        }
                    } else {
                        if (x[7] <= -0.3423603028059006) {
                            if (x[9] <= 1.6252595782279968) {
                                if (x[2] <= 0.08786525204777718) {
                                    if (x[4] <= 1.4467619061470032) {
                                        if (x[8] <= 0.6724058389663696) {
                                            if (x[2] <= 0.031136789359152317) {
                                                return doubleArrayOf(0.0, 1.0)
                                            } else {
                                                if (x[1] <= 1.3790603876113892) {
                                                    return doubleArrayOf(0.0, 1.0)
                                                } else {
                                                    return doubleArrayOf(0.2, 0.8)
                                                }
                                            }
                                        } else {
                                            if (x[0] <= -0.5159978717565536) {
                                                return doubleArrayOf(0.0, 1.0)
                                            } else {
                                                return doubleArrayOf(0.2, 0.8)
                                            }
                                        }
                                    } else {
                                        if (x[3] <= -0.9444987177848816) {
                                            return doubleArrayOf(0.5, 0.5)
                                        } else {
                                            if (x[2] <= -1.7427310347557068) {
                                                return doubleArrayOf(0.0, 1.0)
                                            } else {
                                                return doubleArrayOf(0.2, 0.8)
                                            }
                                        }
                                    }
                                } else {
                                    if (x[1] <= 1.425351083278656) {
                                        return doubleArrayOf(0.0, 1.0)
                                    } else {
                                        return doubleArrayOf(0.8, 0.2)
                                    }
                                }
                            } else {
                                return doubleArrayOf(0.42857142857142855, 0.5714285714285714)
                            }
                        } else {
                            if (x[3] <= 1.0841578841209412) {
                                if (x[9] <= 1.4750841856002808) {
                                    if (x[9] <= -0.3317153751850128) {
                                        if (x[0] <= 0.48482729494571686) {
                                            return doubleArrayOf(1.0, 0.0)
                                        } else {
                                            return doubleArrayOf(0.4, 0.6)
                                        }
                                    } else {
                                        if (x[8] <= -0.03523763734847307) {
                                            if (x[0] <= -0.008809892111457884) {
                                                if (x[9] <= 0.6162676215171814) {
                                                    return doubleArrayOf(0.8, 0.2)
                                                } else {
                                                    return doubleArrayOf(0.16666666666666666, 0.8333333333333334)
                                                }
                                            } else {
                                                if (x[0] <= 0.6171205639839172) {
                                                    if (x[3] <= 0.7127529978752136) {
                                                        return doubleArrayOf(0.2, 0.8)
                                                    } else {
                                                        return doubleArrayOf(0.0, 1.0)
                                                    }
                                                } else {
                                                    return doubleArrayOf(0.42857142857142855, 0.5714285714285714)
                                                }
                                            }
                                        } else {
                                            if (x[1] <= 0.21061913669109344) {
                                                return doubleArrayOf(0.2, 0.8)
                                            } else {
                                                return doubleArrayOf(0.0, 1.0)
                                            }
                                        }
                                    }
                                } else {
                                    if (x[2] <= -1.6598194241523743) {
                                        return doubleArrayOf(0.2857142857142857, 0.7142857142857143)
                                    } else {
                                        return doubleArrayOf(1.0, 0.0)
                                    }
                                }
                            } else {
                                if (x[8] <= -0.3245697170495987) {
                                    return doubleArrayOf(1.0, 0.0)
                                } else {
                                    return doubleArrayOf(0.8, 0.2)
                                }
                            }
                        }
                    }
                } else {
                    if (x[10] <= 1.9228708148002625) {
                        if (x[9] <= -0.15807468444108963) {
                            if (x[10] <= 1.2311298847198486) {
                                if (x[8] <= 0.878075510263443) {
                                    return doubleArrayOf(0.5, 0.5)
                                } else {
                                    if (x[8] <= 0.8955050408840179) {
                                        return doubleArrayOf(0.2, 0.8)
                                    } else {
                                        if (x[10] <= 0.1415889859199524) {
                                            return doubleArrayOf(0.0, 1.0)
                                        } else {
                                            if (x[10] <= 0.232603020966053) {
                                                return doubleArrayOf(0.14285714285714285, 0.8571428571428571)
                                            } else {
                                                return doubleArrayOf(0.0, 1.0)
                                            }
                                        }
                                    }
                                }
                            } else {
                                if (x[9] <= -1.304727554321289) {
                                    if (x[10] <= 1.8102219700813293) {
                                        if (x[8] <= 0.9634808003902435) {
                                            return doubleArrayOf(0.2, 0.8)
                                        } else {
                                            return doubleArrayOf(1.0, 0.0)
                                        }
                                    } else {
                                        return doubleArrayOf(0.0, 1.0)
                                    }
                                } else {
                                    if (x[8] <= 1.2946438789367676) {
                                        return doubleArrayOf(0.0, 1.0)
                                    } else {
                                        return doubleArrayOf(0.3333333333333333, 0.6666666666666666)
                                    }
                                }
                            }
                        } else {
                            if (x[4] <= -0.8128276169300079) {
                                if (x[7] <= -0.41928061842918396) {
                                    if (x[8] <= 1.3016159534454346) {
                                        return doubleArrayOf(0.0, 1.0)
                                    } else {
                                        if (x[8] <= 1.3748202919960022) {
                                            return doubleArrayOf(0.5714285714285714, 0.42857142857142855)
                                        } else {
                                            return doubleArrayOf(0.0, 1.0)
                                        }
                                    }
                                } else {
                                    if (x[8] <= 1.1830942034721375) {
                                        if (x[9] <= 0.17982031404972076) {
                                            return doubleArrayOf(0.0, 1.0)
                                        } else {
                                            return doubleArrayOf(1.0, 0.0)
                                        }
                                    } else {
                                        if (x[9] <= -0.021978620439767838) {
                                            return doubleArrayOf(0.8, 0.2)
                                        } else {
                                            return doubleArrayOf(1.0, 0.0)
                                        }
                                    }
                                }
                            } else {
                                if (x[3] <= 1.5821773409843445) {
                                    return doubleArrayOf(0.0, 1.0)
                                } else {
                                    return doubleArrayOf(0.3333333333333333, 0.6666666666666666)
                                }
                            }
                        }
                    } else {
                        if (x[9] <= -1.4376956224441528) {
                            return doubleArrayOf(1.0, 0.0)
                        } else {
                            if (x[4] <= -0.9797002971172333) {
                                return doubleArrayOf(1.0, 0.0)
                            } else {
                                if (x[7] <= -0.34820735454559326) {
                                    return doubleArrayOf(0.5, 0.5)
                                } else {
                                    return doubleArrayOf(0.0, 1.0)
                                }
                            }
                        }
                    }
                }
            }

        error("unreachable")
    }

    /** Predict a gesture label from an unscaled feature vector. */
    fun predict(features: DoubleArray): String = predictWithProbs(features).first

    /** Same as [predict] but also returns class probabilities. */
    fun predictWithProbs(features: DoubleArray): Pair<String, DoubleArray> {
        require(features.size == N_FEATURES) {
            "expected $N_FEATURES features, got ${features.size}"
        }
        val scaled = DoubleArray(N_FEATURES) {
            (features[it] - scalerMean[it]) / scalerScale[it]
        }
        val probs = score(scaled)
        var best = 0
        for (c in 1 until N_CLASSES) if (probs[c] > probs[best]) best = c
        return labels[best] to probs
    }
}
