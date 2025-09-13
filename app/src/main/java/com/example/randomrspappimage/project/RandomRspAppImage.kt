
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.randomrspappimage.R
import kotlin.random.Random

enum class Hand(
    val title : String,
    val iconRes : Int
){
    SCISSORS("가위", R.drawable.ic_scissors),
    ROCK("바위",R.drawable.ic_rock),
    PAPER("보",R.drawable.ic_paper)

}

enum class GameResult(
    val title: String
){
    WIN("내가 이겼다!"),
    LOSE("컴퓨터 승리!"),
    DRAW("무승부!"),
    NONE("버튼을 눌러 선택하세요!")
}

private fun calculateReaclt(user:Hand,computer:Hand): GameResult{
    return when{
        user == computer -> GameResult.DRAW
        (user == Hand.ROCK && computer == Hand.SCISSORS)||
                (user == Hand.SCISSORS && computer == Hand.PAPER)||
                (user == Hand.PAPER && computer == Hand.ROCK) -> GameResult.WIN
        else -> GameResult.LOSE
    }
}

data class RpsUiState(
    val round : Int = 1,

    val userScore : Int =0,
    val computerScore : Int = 0,

    val user: Hand? = null,
    val computer: Hand? = null,

    val result: GameResult = GameResult.NONE
)

private fun playGame(state: RpsUiState, userChoice: Hand): RpsUiState{
    val round = state.round + 1

    val computer = Hand.entries[Random.nextInt(Hand.entries.size)]
    val result = calculateReaclt(userChoice,computer)

    val (userScore, computerScore) = when(result){
        GameResult.WIN -> state.userScore + 1 to state.computerScore
        GameResult.LOSE -> state.userScore to state.computerScore +1
        else -> state.userScore to state.computerScore
    }

    return state.copy(
        round = round,

        userScore = userScore,
        computerScore = computerScore,

        user = userChoice,
        computer = computer,

        result = result
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RandomIamgeApp(){
    var state by remember { mutableStateOf(RpsUiState()) }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "가위바위보", fontWeight = FontWeight.Bold, fontSize = 20.sp)},
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) {innerpadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(innerpadding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "라운드 : ${state.round}",
                    color = Color.Black,
                    fontWeight = FontWeight.Normal,
                    fontSize = 16.sp
                )
                Text(
                    text = "나 ${state.userScore} : ${state.computerScore} 컴퓨터",
                    color = Color.Black,
                    fontWeight = FontWeight.Normal,
                    fontSize = 16.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = state.result.title,
                fontSize = 22.sp,
                fontWeight = FontWeight.Normal,
                color = Color.Black
            )

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                ChoiceBox("나",state.user)
                Spacer(modifier = Modifier.width(24.dp))
                ChoiceBox("컴퓨터",state.computer)
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text(text = "내 선택", fontSize = 16.sp, fontWeight = FontWeight.Normal, color = Color.Black)
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(34.dp, Alignment.CenterHorizontally)
            ) {
                for (i in Hand.entries){
                    ChoiceButton(hand = i) {
                        state = playGame(state,i)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedButton(onClick = { state = RpsUiState() }) {
                Text(
                    text = "처음부터",
                    color = Color.Black,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Normal
                )
            }
        }
    }

}

@Composable
private fun ChoiceButton(hand: Hand, onClick : () -> Unit){
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            modifier = Modifier
                .size(84.dp)
                .clickable { onClick() },
            painter = painterResource(id = hand.iconRes),
            contentDescription =null
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(text = hand.title, fontSize = 16.sp, fontWeight = FontWeight.Normal, color = Color.Black)
    }
}

@Composable
private fun ChoiceBox(title: String, hand: Hand?){
    Column() {
        Text(
            text = title,
            fontSize = 16.sp,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(RoundedCornerShape(16.dp))
                .border(BorderStroke(1.dp, Color.Black), RoundedCornerShape(16.dp))
                .background(Color.White),
            contentAlignment = Alignment.Center
        ){
            if (hand == null){
                Text(
                    text ="선택 없음",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Normal,
                    color = Color.Black
                )
            }else{
                Image(
                    painter = painterResource(id = hand.iconRes),
                    contentDescription = null,
                    modifier = Modifier
                        .size(120.dp)
                        .padding(12.dp)
                )

            }
        }

    }
}

@Preview
@Composable
private fun Preview(){
    MaterialTheme{
        RandomIamgeApp()
    }
}