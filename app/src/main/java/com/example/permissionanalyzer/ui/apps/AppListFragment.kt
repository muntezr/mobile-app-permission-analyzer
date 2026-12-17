package com.example.permissionanalyzer.ui.apps

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.*
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.permissionanalyzer.R
import com.example.permissionanalyzer.adapter.AppsAdapter
import com.example.permissionanalyzer.databinding.FragmentAppListBinding
import com.example.permissionanalyzer.viewmodel.MainViewModel

class AppListFragment : Fragment() {

    private var _binding: FragmentAppListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MainViewModel by activityViewModels()
    private lateinit var adapter: AppsAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAppListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupSearchBar()
        setupFilters()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        adapter = AppsAdapter { app ->
            val action = AppListFragmentDirections.actionAppListToDetails(app.packageName)
            findNavController().navigate(action)
        }

        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@AppListFragment.adapter
            setHasFixedSize(true) // تحسين الأداء
        }
    }

    private fun observeViewModel() {
        viewModel.appsLiveData.observe(viewLifecycleOwner) { apps ->
            // استخدام submitList بدلاً من تعيين list جديدة
            adapter.submitList(apps)

            // إظهار رسالة إذا كانت القائمة فارغة
            binding.emptyView.isVisible = apps.isEmpty()
            binding.recyclerView.isVisible = apps.isNotEmpty()

            // تحديث العداد
            val total = viewModel.getTotalAppsCount()
            binding.appsCount.text = "عدد التطبيقات: ${if (total > 0) total else apps.size}"
            binding.filteredCount.text = "يُعرض ${apps.size}"
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.loadingLayout.isVisible = isLoading
            binding.recyclerView.isVisible = !isLoading && !binding.emptyView.isVisible
        }
    }

    private fun setupSearchBar() {
        binding.searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val text = s?.toString().orEmpty()
                binding.clearSearchButton.isVisible = text.isNotBlank()
                viewModel.searchApps(text)
            }

            override fun afterTextChanged(s: Editable?) = Unit
        })

        binding.clearSearchButton.setOnClickListener {
            binding.searchEditText.text?.clear()
            viewModel.resetFilter()
        }
    }

    private fun setupFilters() {
        binding.filterChipGroup.setOnCheckedChangeListener { _, checkedId ->
            when (checkedId) {
                R.id.chipAll -> viewModel.resetFilter()
                R.id.chipHighRisk -> viewModel.filterByRiskLevel(com.example.permissionanalyzer.model.RiskLevel.HIGH)
                R.id.chipMediumRisk -> viewModel.filterByRiskLevel(com.example.permissionanalyzer.model.RiskLevel.MEDIUM)
                R.id.chipLowRisk -> viewModel.filterByRiskLevel(com.example.permissionanalyzer.model.RiskLevel.SAFE)
                R.id.chipSystem -> viewModel.filterSystemApps()
                else -> viewModel.resetFilter()
            }
        }
    }



    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
