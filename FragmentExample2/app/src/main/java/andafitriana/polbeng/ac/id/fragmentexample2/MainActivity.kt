package andafitriana.polbeng.ac.id.fragmentexample2

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import andafitriana.polbeng.ac.id.fragmentexample2.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity(), Coordinator {

    private lateinit var binding: ActivityMainBinding
    private lateinit var fragBookDescription: BookDescription
    private lateinit var fragBookTitle: BookTitle

    private val BOOK_TITLE_TAG = "bookTitleFragment"
    private val BOOK_DESCRIPTION_TAG = "bookDescriptionFragment"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Atur insets untuk menghindari area status bar / nav bar tertimpa layout
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        if (savedInstanceState == null) {
            fragBookTitle = BookTitle()
            fragBookDescription = BookDescription()
        } else {
            fragBookTitle =
                supportFragmentManager.findFragmentByTag(BOOK_TITLE_TAG) as BookTitle
            fragBookDescription =
                supportFragmentManager.findFragmentByTag(BOOK_DESCRIPTION_TAG) as BookDescription
        }

        if (!fragBookTitle.isInLayout) {
            supportFragmentManager
                .beginTransaction()
                .replace(binding.fragtop.id, fragBookTitle, BOOK_TITLE_TAG)
                .replace(binding.fragbottom.id, fragBookDescription, BOOK_DESCRIPTION_TAG)
                .commit()
        }
    }

    override fun onBookChanged(index: Int) {
        fragBookDescription.changeDescription(index)
    }
}
