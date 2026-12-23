# Model card: digit_landmarks_v1

The camera check uses the app's original model, unchanged. No new model was trained. What changed is how the hand is handed to it, and what is made of its answer.

| | |
|---|---|
| Task | One hand, one still sign: an Indian Sign Language number from 0 to 9 |
| Model | `digit_landmarks_v1.tflite`, the same file as `model/gesture_model.tflite` |
| Input | 42 numbers: the 21 MediaPipe hand points, as positions in an upright square picture |
| Output | 10 scores. They are not calibrated, so the app never shows them as percentages |
| Hand tracker | `hand_landmarker.task`, Google's MediaPipe model (SHA-256 `fbc2a30080c3c557093b5ddfc334698132eb341044ccee322ccf8bcf3607cde1`), following the hand from frame to frame, hand finding confidence 0.5 |
| Rule in the app | A frame counts when its top score is at least 0.85. A number is shown when 4 of the last 6 frames agree. A hand whose longest side is under a quarter of the picture's shorter side gets "Move closer" |
| Phones | arm64-v8a and armeabi-v7a |

## Where the model came from

There is no record of what it was trained on or how, and no training code for it in the repository. `model/train_model.py` is another script that makes a different kind of model. The app's model answers with American Sign Language numbers.

## What the app does before asking the model

The model reads screen positions, so it only knows a hand where its photos had it. The app therefore

- puts the box round the 21 points where hands are in the project's old photo folder: centre 0.487 across and 0.535 down, longer side 0.736;
- mirrors the hand when the tracker calls it "Left", because the tracker calls the hand in those photos "Right".

`model/hand_shape.py` does the same sums as `HandShape.kt`. A unit test compares them. On those old photos, placed at random spots in a phone shaped picture, this took right answers from 57% to 96% for the hand in the photos and from 6% to 94% for the other hand.

## From American to Indian numbers

`IslNumbers.kt` does this with the model's answer.

| Indian number | How it is read |
|---|---|
| 0, 1, 2, 4, 5 | The model's own answer. These look the same in both languages |
| 3 | The model's "6", which is the same hand |
| 8 | The model's "3", which is the same hand |
| 6 | Little finger up, the others closed |
| 7 | Index finger hooked, the others closed |
| 9 | Thumb pointing down, the fingers closed |

Any other answer from the model is an American sign and counts for nothing.

## Scores

Measured on the [ISL number photos](https://data.mendeley.com/datasets/2tj6c7pzfk/1), made by four people, with the repeated files left out.

| | Photos | Right | Wrong | Not read |
|---|---|---|---|---|
| As photographed | 174 | 171 | 0 | 3 |
| Mirrored, as the other hand | 174 | 170 | 0 | 4 |

Read these with care.

- It is four people, each holding a sign several times over, so far fewer than 174 separate tries.
- The rules for 6, 7 and 9 were written by looking at these photos, and the app's ten number pictures are among them. Their scores are not a test on anything unseen.
- 5 and 7 are missed most often. Counting both rows, 5 was not read in 4 of 34 pictures, and 7 in 3 of 30, where the tracker did not find the hand with the hooked finger.
- These are still pictures read by MediaPipe in Python on a computer, not a camera. On an emulator, the app's own code reads the ten pictures in the lesson correctly.

On the old photos, American 7, 8 and 9 were given a number for 1 of 529 hands.

## Phone test

Not tried with a real hand yet. The camera check stays "experimental".

## Known limits

- Hold the hand as the number's picture does. 0 and 7 are side views. For the others show your palm: with the back of the hand to the camera the number is often wrong.
- It only knows the ten numbers, so it can show one for a hand that is not signing a number.
- It reads one hand. Some ISL users sign 6 to 9 with two hands.
- No ISL user has checked the photos, the signs or the finger rules.
