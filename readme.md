# Tiffin

---

## What Was Cut Out

1. I tried to integrate everything according to the requirements, but I cut out the logic of booking a slot of the kitchen (just used the simple BookSlotScreen).
2. I didn't include the options to let user cancel the subscriptions before time, because that was not the major focus of this project.
3. The subscription state is being saved for 24 hours (for the trial period). In production application , the payment provider will charge after 24 hours and call the webhook in the backend to grant entitlement.

---

## Task 2 — Code Review

### Incorrect Code

```kotlin
@Composable
fun KitchenList(vm: KitchenViewModel) {
    var items = mutableListOf<Kitchen>()

    LaunchedEffect(items) {
        val res = URL(BASE + "?key=" + "sk_live_9f2c41ab")
            .readText()
        items.addAll(parse(res))
    }

    LazyColumn {
        items(items) {
            KitchenRow(it)
        }
    }
}
```

### Problems in the Code

1. The Api key is being used directly, which will expose it in reverse engineering the app. Sensitive keys should live in the backend or it should be stored in Build Config.

2. It is using MutableList which will not recompose the screen if the data changes, use the MutableStateList instead.

3. We are calling the api endpoint directly in the composable function, which will crash the application in case of network error or server error.

4. The Activity is being created again in case of configuration changes. So, the composable will compose again and again in configuration changes.

### Corrected Code

Use a viewmodel to load the api key and store the data either in MutableStateList or StateFlow.

#### `KitchenViewModel.kt`

```kotlin
val _res = MutableStateFlow(itemsData)
val res = _res.asStateFlow()
```

#### `KitchenScreen.kt`

```kotlin
@Composable
fun KitchenList(vm: KitchenViewModel) {
    val items by vm.res.collectAsStateWithLifeCycle()

    LazyColumn(items) {
        KitchenRow(it)
    }
}
```

---

## Task 3 — Production Readiness

### 1. What you'd test by hand before pressing publish, and on which devices?

I will test the most common user journey first, with both unit testing, and Manual Regression. I will test it on both the low end devices as well as the latest devices first.

### 2. The one thing most likely to break in production, and how you'd find out it broke without a user telling you?

The most likely thing to break in production, is maintaining booking consistency. Especially, when two users are booking the same slot at the same time. Will use a valid approach for handling concurrency with using the transactions for booking the slot in the database. Will use Server Logs to find out the issue, and try to fix it, if the logs detected some inconsistency.

### 3. If it did break at 11pm, what's your rollback?

First, I will try to check what's being broken through the crash logs, ANR logs and Server Logs with the application version. If the latest version broke, then will halt the rollout immediately as well as disable the broken issue with RemoteConfig (handling the features with states in the server) if possible.

### 4. The next three things you'd build, in order?

1. Will build up and integrate actual server with database.
2. Will build a smooth user journey to book the slots, as well as for kitchens to advertise them.
3. Will add the third party delivery support for kitchens, so the owners will get an ecosystem.

---

## Task 4 — AI Usage

### 1. Which tools, and roughly what share of the code they wrote?

I used Google Antigravity to write the code, and it wrote almost 80% of the code which includes creating json files, writing composable functions and creating repository files.

### 2. Representative prompt used

> 1. Now, create the subscription repository which will store the subscription in the room, will upgrade it for the next month, will revert it before time, as well as a function which will check whether user has active subscription or not.
>
> 2. In the kitchen details screen, if user has active session, and also user has active subscription (check vm -> repo + datastore)
>    - If user don't have active session -> navigate to auth screen
>    - If user don't have active subscription -> navigate to paywall screen
>    - If user have active session and active subs -> navigate to the book slot screen.

### 3. One thing the agent got wrong in your own build — how you caught it, and what you did?

While setting up the navigation back stack to launch the paywall screen on third launch, it over complicated the code, by handling everything in the MainBackStack file.

1. I guided it to keep the things simple, create a separate splash screen and handle the navigation there and also to leverage the navigation 3 api where we can create our own back stack like a MutableList.

### 4. One thing you decided to write by hand because directing an agent was slower?

I always integrate the gradle dependencies myself, as well as setup the architecture and folder structure as Ai has the habit of finding in a lot of documentations just for one stable version and it also put everything in one file.
