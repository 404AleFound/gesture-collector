package dev.gc

/** Auto-generated from a scikit-learn DecisionTree pipeline.
 *  source: DecisionTree.joblib
 *  16 features / 2 classes
 *  Do not edit by hand -- regenerate via the auto-algorithm skill.
 */
object GestureDecisionTree {

    val featureNames: List<String> = listOf("length", "disp_total_dx", "disp_total_dy", "disp_max_dx", "disp_max_dy", "velocity_max", "velocity_mean", "velocity_std", "curvature_rmse", "curvature_max", "curvature_mean", "convex_orientation", "position_begin_x", "position_begin_y", "position_end_x", "position_end_y")
    val labels: List<String> = listOf("LEFT_HAND", "RIGHT_HAND")
    private const val N_FEATURES = 16
    private const val N_CLASSES = 2

    private val scalerMean: DoubleArray = doubleArrayOf(0.29073540219314975, -0.00036279749378042745, 0.0009280995267712333, 0.21560194815846423, 0.10714750799891855, 0.02514823749247875, 0.0021134789913462328, 0.007462592655860282, 0.0007739173213690474, 5.820939167847954, 3.0388632126026205, 0.3812871822606814, 0.523380913938886, 0.6250698546971339, 0.5230181164451069, 0.6259979542239039)
    private val scalerScale: DoubleArray = doubleArrayOf(0.08421800538313225, 0.25433213266720084, 0.14860086894207464, 0.13787750507587554, 0.10346099761894335, 0.025514627756739235, 0.0008407060552240639, 0.008192220764135012, 0.0008925778061101814, 5.069444136244596, 2.6195381505445683, 0.9235786842471967, 0.24381428506599256, 0.1255082033523926, 0.21719688664559636, 0.09865822205969842)

    private fun score(x: DoubleArray): DoubleArray {
    if (x[14] <= -0.3216768801212311) {
                if (x[15] <= -1.3950212001800537) {
                    if (x[4] <= -0.7683749794960022) {
                        if (x[5] <= -0.7474464178085327) {
                            return doubleArrayOf(0.4444444444444444, 0.5555555555555556)
                        } else {
                            if (x[12] <= 0.15066863596439362) {
                                return doubleArrayOf(0.0, 1.0)
                            } else {
                                if (x[15] <= -1.7719319462776184) {
                                    return doubleArrayOf(0.4, 0.6)
                                } else {
                                    return doubleArrayOf(0.0, 1.0)
                                }
                            }
                        }
                    } else {
                        return doubleArrayOf(1.0, 0.0)
                    }
                } else {
                    if (x[12] <= 0.9736858606338501) {
                        if (x[11] <= -0.4128367304801941) {
                            if (x[3] <= -0.4270860031247139) {
                                return doubleArrayOf(0.0, 1.0)
                            } else {
                                return doubleArrayOf(1.0, 0.0)
                            }
                        } else {
                            if (x[15] <= -1.1282840967178345) {
                                if (x[4] <= -0.7960222363471985) {
                                    return doubleArrayOf(0.0, 1.0)
                                } else {
                                    return doubleArrayOf(1.0, 0.0)
                                }
                            } else {
                                if (x[12] <= 0.7254203259944916) {
                                    if (x[15] <= -0.8170910775661469) {
                                        if (x[7] <= 0.9968287348747253) {
                                            if (x[13] <= -0.6333767473697662) {
                                                return doubleArrayOf(0.8, 0.2)
                                            } else {
                                                return doubleArrayOf(1.0, 0.0)
                                            }
                                        } else {
                                            return doubleArrayOf(0.3333333333333333, 0.6666666666666666)
                                        }
                                    } else {
                                        return doubleArrayOf(1.0, 0.0)
                                    }
                                } else {
                                    if (x[7] <= -0.5031198710203171) {
                                        return doubleArrayOf(0.42857142857142855, 0.5714285714285714)
                                    } else {
                                        if (x[8] <= -0.3997948318719864) {
                                            return doubleArrayOf(0.8, 0.2)
                                        } else {
                                            return doubleArrayOf(1.0, 0.0)
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        if (x[13] <= -0.6424928903579712) {
                            return doubleArrayOf(1.0, 0.0)
                        } else {
                            if (x[1] <= -1.9514655470848083) {
                                return doubleArrayOf(0.8, 0.2)
                            } else {
                                if (x[9] <= -0.411749467253685) {
                                    if (x[14] <= -0.34840063750743866) {
                                        if (x[6] <= 1.534301221370697) {
                                            return doubleArrayOf(0.0, 1.0)
                                        } else {
                                            return doubleArrayOf(0.3333333333333333, 0.6666666666666666)
                                        }
                                    } else {
                                        return doubleArrayOf(0.4, 0.6)
                                    }
                                } else {
                                    return doubleArrayOf(0.3333333333333333, 0.6666666666666666)
                                }
                            }
                        }
                    }
                }
            } else {
                if (x[12] <= -0.41047942638397217) {
                    if (x[2] <= 0.10924822092056274) {
                        if (x[10] <= -0.6061789095401764) {
                            if (x[13] <= -1.1788326501846313) {
                                if (x[14] <= 0.4456759989261627) {
                                    if (x[12] <= -0.9886321425437927) {
                                        return doubleArrayOf(0.0, 1.0)
                                    } else {
                                        return doubleArrayOf(0.2, 0.8)
                                    }
                                } else {
                                    return doubleArrayOf(0.8, 0.2)
                                }
                            } else {
                                if (x[13] <= 0.0807294687256217) {
                                    if (x[12] <= -1.6433048248291016) {
                                        return doubleArrayOf(0.0, 1.0)
                                    } else {
                                        if (x[14] <= -0.19378473609685898) {
                                            return doubleArrayOf(0.6, 0.4)
                                        } else {
                                            if (x[12] <= -0.7063575983047485) {
                                                return doubleArrayOf(1.0, 0.0)
                                            } else {
                                                if (x[13] <= -0.8734378218650818) {
                                                    return doubleArrayOf(1.0, 0.0)
                                                } else {
                                                    return doubleArrayOf(0.6, 0.4)
                                                }
                                            }
                                        }
                                    }
                                } else {
                                    if (x[12] <= -1.1110643148422241) {
                                        return doubleArrayOf(0.8, 0.2)
                                    } else {
                                        if (x[2] <= 0.07074996083974838) {
                                            if (x[12] <= -0.48019784688949585) {
                                                if (x[5] <= 2.4286469221115112) {
                                                    return doubleArrayOf(0.0, 1.0)
                                                } else {
                                                    return doubleArrayOf(0.2, 0.8)
                                                }
                                            } else {
                                                return doubleArrayOf(0.2857142857142857, 0.7142857142857143)
                                            }
                                        } else {
                                            return doubleArrayOf(0.42857142857142855, 0.5714285714285714)
                                        }
                                    }
                                }
                            }
                        } else {
                            if (x[13] <= -0.011952206492424011) {
                                if (x[14] <= -0.2033289596438408) {
                                    return doubleArrayOf(0.4, 0.6)
                                } else {
                                    return doubleArrayOf(1.0, 0.0)
                                }
                            } else {
                                if (x[14] <= 0.10208509163931012) {
                                    return doubleArrayOf(1.0, 0.0)
                                } else {
                                    if (x[8] <= -0.48147930204868317) {
                                        return doubleArrayOf(0.2, 0.8)
                                    } else {
                                        return doubleArrayOf(0.0, 1.0)
                                    }
                                }
                            }
                        }
                    } else {
                        if (x[15] <= -1.420148491859436) {
                            if (x[6] <= 1.5277052521705627) {
                                return doubleArrayOf(0.0, 1.0)
                            } else {
                                return doubleArrayOf(0.2, 0.8)
                            }
                        } else {
                            if (x[12] <= -0.7828777432441711) {
                                return doubleArrayOf(1.0, 0.0)
                            } else {
                                if (x[0] <= 0.8491424024105072) {
                                    return doubleArrayOf(0.42857142857142855, 0.5714285714285714)
                                } else {
                                    return doubleArrayOf(1.0, 0.0)
                                }
                            }
                        }
                    }
                } else {
                    if (x[6] <= 1.0726317763328552) {
                        if (x[13] <= 1.7702757120132446) {
                            if (x[6] <= -1.5609650015830994) {
                                if (x[12] <= 1.1743386387825012) {
                                    if (x[3] <= -1.1998775005340576) {
                                        return doubleArrayOf(1.0, 0.0)
                                    } else {
                                        return doubleArrayOf(0.6, 0.4)
                                    }
                                } else {
                                    return doubleArrayOf(0.0, 1.0)
                                }
                            } else {
                                if (x[1] <= 1.5011433959007263) {
                                    if (x[14] <= -0.09643414616584778) {
                                        if (x[9] <= -0.17859086394309998) {
                                            if (x[5] <= -0.8028280735015869) {
                                                if (x[12] <= 1.2899692058563232) {
                                                    return doubleArrayOf(0.16666666666666666, 0.8333333333333334)
                                                } else {
                                                    return doubleArrayOf(0.8571428571428571, 0.14285714285714285)
                                                }
                                            } else {
                                                if (x[6] <= 0.771282821893692) {
                                                    if (x[4] <= -0.7259823977947235) {
                                                        if (x[4] <= -0.8328854739665985) {
                                                            return doubleArrayOf(0.0, 1.0)
                                                        } else {
                                                            return doubleArrayOf(0.4, 0.6)
                                                        }
                                                    } else {
                                                        return doubleArrayOf(0.0, 1.0)
                                                    }
                                                } else {
                                                    return doubleArrayOf(0.6, 0.4)
                                                }
                                            }
                                        } else {
                                            if (x[15] <= -0.5174954235553741) {
                                                return doubleArrayOf(1.0, 0.0)
                                            } else {
                                                return doubleArrayOf(0.6, 0.4)
                                            }
                                        }
                                    } else {
                                        if (x[5] <= -0.7690303921699524) {
                                            if (x[1] <= -0.5886796116828918) {
                                                if (x[14] <= 0.4132256805896759) {
                                                    if (x[13] <= 0.07921060174703598) {
                                                        if (x[14] <= 0.2815159261226654) {
                                                            return doubleArrayOf(0.0, 1.0)
                                                        } else {
                                                            return doubleArrayOf(0.16666666666666666, 0.8333333333333334)
                                                        }
                                                    } else {
                                                        return doubleArrayOf(0.5555555555555556, 0.4444444444444444)
                                                    }
                                                } else {
                                                    if (x[2] <= 0.011720324400812387) {
                                                        return doubleArrayOf(0.4, 0.6)
                                                    } else {
                                                        return doubleArrayOf(0.875, 0.125)
                                                    }
                                                }
                                            } else {
                                                if (x[3] <= -1.2991072535514832) {
                                                    if (x[2] <= 1.558053195476532) {
                                                        if (x[5] <= -0.8972618579864502) {
                                                            if (x[12] <= 0.8512531816959381) {
                                                                return doubleArrayOf(0.8333333333333334, 0.16666666666666666)
                                                            } else {
                                                                if (x[10] <= 1.0248744487762451) {
                                                                    return doubleArrayOf(0.2, 0.8)
                                                                } else {
                                                                    return doubleArrayOf(0.0, 1.0)
                                                                }
                                                            }
                                                        } else {
                                                            if (x[7] <= -0.755547285079956) {
                                                                return doubleArrayOf(0.0, 1.0)
                                                            } else {
                                                                if (x[14] <= 0.6022006571292877) {
                                                                    return doubleArrayOf(0.0, 1.0)
                                                                } else {
                                                                    return doubleArrayOf(0.4, 0.6)
                                                                }
                                                            }
                                                        }
                                                    } else {
                                                        if (x[6] <= -1.3031314015388489) {
                                                            return doubleArrayOf(1.0, 0.0)
                                                        } else {
                                                            return doubleArrayOf(0.6, 0.4)
                                                        }
                                                    }
                                                } else {
                                                    if (x[1] <= 1.3886647820472717) {
                                                        if (x[13] <= -1.8944587707519531) {
                                                            return doubleArrayOf(0.4, 0.6)
                                                        } else {
                                                            if (x[12] <= 0.012932243756949902) {
                                                                if (x[12] <= -0.08399328961968422) {
                                                                    return doubleArrayOf(0.0, 1.0)
                                                                } else {
                                                                    return doubleArrayOf(0.6, 0.4)
                                                                }
                                                            } else {
                                                                if (x[4] <= 1.5576797127723694) {
                                                                    return doubleArrayOf(0.0, 1.0)
                                                                } else {
                                                                    if (x[6] <= -1.3016180396080017) {
                                                                        return doubleArrayOf(0.4, 0.6)
                                                                    } else {
                                                                        if (x[7] <= -0.742562860250473) {
                                                                            return doubleArrayOf(0.0, 1.0)
                                                                        } else {
                                                                            return doubleArrayOf(0.3333333333333333, 0.6666666666666666)
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    } else {
                                                        return doubleArrayOf(0.6, 0.4)
                                                    }
                                                }
                                            }
                                        } else {
                                            if (x[14] <= 0.11735575273633003) {
                                                if (x[10] <= -0.3687337636947632) {
                                                    if (x[13] <= 0.2843265235424042) {
                                                        return doubleArrayOf(0.0, 1.0)
                                                    } else {
                                                        if (x[6] <= 0.07308854907751083) {
                                                            return doubleArrayOf(0.0, 1.0)
                                                        } else {
                                                            return doubleArrayOf(0.5, 0.5)
                                                        }
                                                    }
                                                } else {
                                                    if (x[15] <= -0.598676472902298) {
                                                        return doubleArrayOf(1.0, 0.0)
                                                    } else {
                                                        return doubleArrayOf(0.0, 1.0)
                                                    }
                                                }
                                            } else {
                                                if (x[2] <= -1.8002483248710632) {
                                                    if (x[1] <= 0.022617953829467297) {
                                                        return doubleArrayOf(0.8, 0.2)
                                                    } else {
                                                        if (x[13] <= 1.7170976996421814) {
                                                            if (x[1] <= 0.4040677845478058) {
                                                                return doubleArrayOf(0.0, 1.0)
                                                            } else {
                                                                return doubleArrayOf(0.2, 0.8)
                                                            }
                                                        } else {
                                                            return doubleArrayOf(0.4, 0.6)
                                                        }
                                                    }
                                                } else {
                                                    if (x[1] <= 1.4343082308769226) {
                                                        if (x[14] <= 1.7188710570335388) {
                                                            if (x[15] <= 0.37549303472042084) {
                                                                if (x[12] <= -0.38327229022979736) {
                                                                    return doubleArrayOf(0.16666666666666666, 0.8333333333333334)
                                                                } else {
                                                                    if (x[5] <= -0.545513778924942) {
                                                                        if (x[14] <= 0.49148809909820557) {
                                                                            if (x[9] <= 0.4820510894060135) {
                                                                                if (x[7] <= -0.5644195675849915) {
                                                                                    return doubleArrayOf(0.0, 1.0)
                                                                                } else {
                                                                                    if (x[10] <= -0.854841560125351) {
                                                                                        return doubleArrayOf(0.0, 1.0)
                                                                                    } else {
                                                                                        return doubleArrayOf(0.4, 0.6)
                                                                                    }
                                                                                }
                                                                            } else {
                                                                                return doubleArrayOf(0.4, 0.6)
                                                                            }
                                                                        } else {
                                                                            return doubleArrayOf(0.0, 1.0)
                                                                        }
                                                                    } else {
                                                                        return doubleArrayOf(0.0, 1.0)
                                                                    }
                                                                }
                                                            } else {
                                                                if (x[1] <= -0.47457073628902435) {
                                                                    if (x[13] <= 0.40739525854587555) {
                                                                        if (x[14] <= 0.24524805694818497) {
                                                                            return doubleArrayOf(0.2, 0.8)
                                                                        } else {
                                                                            return doubleArrayOf(0.0, 1.0)
                                                                        }
                                                                    } else {
                                                                        return doubleArrayOf(0.8, 0.2)
                                                                    }
                                                                } else {
                                                                    if (x[15] <= 1.0036779642105103) {
                                                                        return doubleArrayOf(0.0, 1.0)
                                                                    } else {
                                                                        if (x[6] <= 0.21335703134536743) {
                                                                            if (x[3] <= -1.2540029883384705) {
                                                                                return doubleArrayOf(0.3333333333333333, 0.6666666666666666)
                                                                            } else {
                                                                                if (x[8] <= -0.26680178940296173) {
                                                                                    if (x[9] <= -0.0779065378010273) {
                                                                                        if (x[6] <= -0.1622643992304802) {
                                                                                            return doubleArrayOf(0.0, 1.0)
                                                                                        } else {
                                                                                            return doubleArrayOf(0.2, 0.8)
                                                                                        }
                                                                                    } else {
                                                                                        return doubleArrayOf(0.25, 0.75)
                                                                                    }
                                                                                } else {
                                                                                    return doubleArrayOf(0.0, 1.0)
                                                                                }
                                                                            }
                                                                        } else {
                                                                            return doubleArrayOf(0.3333333333333333, 0.6666666666666666)
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        } else {
                                                            return doubleArrayOf(0.2857142857142857, 0.7142857142857143)
                                                        }
                                                    } else {
                                                        if (x[14] <= 1.3657358884811401) {
                                                            return doubleArrayOf(0.0, 1.0)
                                                        } else {
                                                            return doubleArrayOf(0.6, 0.4)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                } else {
                                    if (x[9] <= -0.6583721339702606) {
                                        return doubleArrayOf(1.0, 0.0)
                                    } else {
                                        return doubleArrayOf(0.16666666666666666, 0.8333333333333334)
                                    }
                                }
                            }
                        } else {
                            if (x[2] <= -1.9106091856956482) {
                                if (x[3] <= -0.9292505383491516) {
                                    return doubleArrayOf(0.0, 1.0)
                                } else {
                                    return doubleArrayOf(0.3333333333333333, 0.6666666666666666)
                                }
                            } else {
                                if (x[1] <= 0.0014264711644500494) {
                                    if (x[2] <= -1.3382736444473267) {
                                        return doubleArrayOf(0.6, 0.4)
                                    } else {
                                        return doubleArrayOf(0.4, 0.6)
                                    }
                                } else {
                                    if (x[13] <= 1.9981820583343506) {
                                        return doubleArrayOf(1.0, 0.0)
                                    } else {
                                        return doubleArrayOf(0.6666666666666666, 0.3333333333333333)
                                    }
                                }
                            }
                        }
                    } else {
                        if (x[13] <= -0.5999504029750824) {
                            if (x[12] <= 1.3443835377693176) {
                                if (x[15] <= -0.878942996263504) {
                                    return doubleArrayOf(1.0, 0.0)
                                } else {
                                    if (x[12] <= 1.1420302987098694) {
                                        return doubleArrayOf(0.6, 0.4)
                                    } else {
                                        return doubleArrayOf(1.0, 0.0)
                                    }
                                }
                            } else {
                                return doubleArrayOf(0.2, 0.8)
                            }
                        } else {
                            if (x[10] <= -0.1834956854581833) {
                                return doubleArrayOf(0.0, 1.0)
                            } else {
                                return doubleArrayOf(0.4, 0.6)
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
