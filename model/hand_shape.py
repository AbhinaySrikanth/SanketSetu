"""The 42 numbers the digit model reads. ml/HandShape.kt does the same sums on the phone; keep the two in step.

The model reads screen positions, so it only knows a hand where the photos it was checked on have it: filling
about three quarters of a square picture, near the middle, and always the same hand. Any hand is put there first.
"""
import numpy as np

CENTRE_X, CENTRE_Y, SIZE = 0.487, 0.535, 0.736


def hand_shape(points, aspect, other=False):
    """points: 21 x 2, x and y from 0 to 1 in the upright picture. aspect: width divided by height.
    other: the tracker says this is not the hand the photos show, so it is mirrored."""
    p = np.asarray(points, dtype=np.float32).reshape(21, 2) * np.array([aspect, 1.0], dtype=np.float32)
    low, high = p.min(0), p.max(0)
    p = (p - (low + high) / 2) * (SIZE / max(1e-6, float((high - low).max())))
    if other:
        p = p * np.array([-1.0, 1.0], dtype=np.float32)
    return (p + np.array([CENTRE_X, CENTRE_Y], dtype=np.float32)).reshape(42).astype(np.float32)
