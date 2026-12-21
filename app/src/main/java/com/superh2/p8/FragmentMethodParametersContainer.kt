package com.superh2.p8


import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import com.google.android.material.tabs.TabLayout
import com.superh2.library.myInterface.RenameListener
import com.superh2.library.utils.FileUtils
import com.superh2.library.utils.ParamsHelper.paramMethodParamsGroup
import com.superh2.p8.FragmentMain.Companion.selectedMethodParams
import com.superh2.p8.databinding.FragmentMethodParametersContainerBinding
import com.superh2.p8.dialogs.DialogFragment_Params_Groups_Rename
import com.superh2.p8.utils.ViewUtils.fullScreen

/**
 *@Description 方法参数设置容器界面
 *@Author  Noddy
 */
class FragmentMethodParametersContainer : FragmentBase<FragmentMethodParametersContainerBinding>(FragmentMethodParametersContainerBinding::inflate), View.OnClickListener, View.OnLongClickListener
{
    private var imgLogo: ImageView? = null

    // 当前选择参数组Index
    var selectedMethodParamsIndex = 0

    companion object
    {
        fun newInstance() = FragmentMethodParametersContainer()
    }

    //    override fun initWidget()
//    {
//        // 默认选中主界面当前选择的参数组
//        val currentIndex = if (paramMethodParamsGroup.methodParamsGroup.isEmpty()) 0
//        else paramMethodParamsGroup.selectedGroupIndex.coerceIn(0, paramMethodParamsGroup.methodParamsGroup.size - 1)
//
//        selectedMethodParams = paramMethodParamsGroup.methodParamsGroup[currentIndex]
//        selectedMethodParamsIndex = currentIndex
//        this.replaceFragmentNow(R.id.framelayout_method_parameters_container, FragmentMethodParameters.newInstance(currentIndex), "FragmentMethodParameters")
//
//        val btnReturn = mActivity?.findViewById(R.id.btnReturn) as Button
//        btnReturn.visibility = View.VISIBLE
//        btnReturn.setOnClickListener(this)
//
//        imgLogo = mActivity?.findViewById(R.id.img_logo) as ImageView
//        imgLogo?.setOnLongClickListener(this)
//
//        // TabLayout
//        for (i in 1..20)
//        {
//            val selectedIndex = i - 1
//            val parent = LayoutInflater.from(context).inflate(R.layout.custom_tab_title, null)
//            val tv = parent.findViewById<TextView>(R.id.tv_tab_title)
//            tv.text = paramMethodParamsGroup.methodParamsGroup[selectedIndex].groupName
//            binding.tabLayout.addTab(binding.tabLayout.newTab().setCustomView(parent))
//
//            // 长按事件
//            parent.setOnLongClickListener {
//                DialogFragment_Params_Groups_Rename.newInstance().setDialogContent(getString(R.string.parameter_group_rename), selectedIndex, getString(R.string.confirm), getString(R.string.cancel), object : RenameListener
//                {
//                    override fun confirm(index: Int, newValue: String)
//                    {
//                        paramMethodParamsGroup.methodParamsGroup[index].groupName = newValue
//                        FileUtils.saveMethodParametersGroup(paramMethodParamsGroup, true)
//                        // 刷新界面
//                        binding.tabLayout.getTabAt(index)?.customView?.findViewById<TextView>(R.id.tv_tab_title)?.text = newValue
//                    }
//
//                    override fun cancel()
//                    {
//                    }
//                }).show(parentFragmentManager, null)
//                true
//            }
//            // 点击事件
//            parent.setOnClickListener {
//                val tab = binding.tabLayout.getTabAt(selectedIndex)
//                tab?.select()
//
//                if (selectedIndex != selectedMethodParamsIndex)
//                {
//                    selectedMethodParams = paramMethodParamsGroup.methodParamsGroup[selectedIndex]
//                    selectedMethodParamsIndex = selectedIndex
//
//                    // 先切换内页（立即生效，避免界面停留在上一个tab的参数）
//                    replaceFragmentNow(R.id.framelayout_method_parameters_container, FragmentMethodParameters.newInstance(selectedIndex), "FragmentMethodParameters")
//
//                    // 再同步主界面并落盘
//                    // （写盘是同步SD卡IO，必须放在界面切换之后，否则会阻塞主线程导致界面延迟刷新）
//                    if (paramMethodParamsGroup.selectedGroupIndex != selectedIndex)
//                    {
//                        paramMethodParamsGroup.selectedGroupIndex = selectedIndex
//                        FileUtils.saveMethodParametersGroup(paramMethodParamsGroup, true)
//                    }
//                }
//            }
//        }
//
//        // 选中当前参数组对应的tab
//        binding.tabLayout.getTabAt(currentIndex)?.select()
//
//        val btnNext = mActivity?.findViewById(R.id.btnFunctionRight) as Button
//        btnNext.visibility = View.GONE
//    }
    override fun initWidget()
    {
        // 默认选中主界面当前选择的参数组
        val currentIndex = if (paramMethodParamsGroup.methodParamsGroup.isEmpty()) 0
        else paramMethodParamsGroup.selectedGroupIndex.coerceIn(0, paramMethodParamsGroup.methodParamsGroup.size - 1)

        selectedMethodParams = paramMethodParamsGroup.methodParamsGroup[currentIndex]
        selectedMethodParamsIndex = currentIndex
        this.replaceFragment(R.id.framelayout_method_parameters_container, FragmentMethodParameters.newInstance(currentIndex), "FragmentMethodParameters")

        val btnReturn = mActivity?.findViewById(R.id.btnReturn) as Button
        btnReturn.visibility = View.VISIBLE
        btnReturn.setOnClickListener(this)

        imgLogo = mActivity?.findViewById(R.id.img_logo) as ImageView
        imgLogo?.setOnLongClickListener(this)

        // TabLayout
        for (i in 1..20)
        {
            val selectedIndex = i - 1
            val parent = LayoutInflater.from(context).inflate(R.layout.custom_tab_title, null)
            val tv = parent.findViewById<TextView>(R.id.tv_tab_title)
            tv.text = paramMethodParamsGroup.methodParamsGroup[selectedIndex].groupName
            binding.tabLayout.addTab(binding.tabLayout.newTab().setCustomView(parent))

            // 长按事件（改名）
            // 注意：长按监听会让自定义view变成longClickable，从而消费掉点击事件，
            //      所以下面的点击事件必须主动调select()把选中变化通知给TabLayout
            parent.setOnLongClickListener {
                DialogFragment_Params_Groups_Rename.newInstance().setDialogContent(getString(R.string.parameter_group_rename), selectedIndex, getString(R.string.confirm), getString(R.string.cancel), object : RenameListener
                {
                    override fun confirm(index: Int, newValue: String)
                    {
                        paramMethodParamsGroup.methodParamsGroup[index].groupName = newValue
                        FileUtils.saveMethodParametersGroup(paramMethodParamsGroup, true)
                        // 刷新界面
                        binding.tabLayout.getTabAt(index)?.customView?.findViewById<TextView>(R.id.tv_tab_title)?.text = newValue
                    }

                    override fun cancel()
                    {
                    }
                }).show(parentFragmentManager, null)
                true
            }
            // 点击事件：只负责选中tab，实际切换逻辑统一在onTabSelected里处理
            parent.setOnClickListener {
                binding.tabLayout.getTabAt(selectedIndex)?.select()
            }
        }

        // 切换参数组的统一入口
        // （选中变化统一在这里处理，点击自定义view或tab空白处都能正确切换）
        binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener
        {
            override fun onTabSelected(tab: TabLayout.Tab)
            {
                val selectedIndex = tab.position
                if (selectedIndex == selectedMethodParamsIndex) return

                selectedMethodParams = paramMethodParamsGroup.methodParamsGroup[selectedIndex]
                selectedMethodParamsIndex = selectedIndex

                replaceFragment(R.id.framelayout_method_parameters_container, FragmentMethodParameters.newInstance(selectedIndex), "FragmentMethodParameters")

                // 再同步主界面并落盘
                // （写盘是同步SD卡IO，必须放在界面切换之后，否则会阻塞主线程导致界面延迟刷新）
                if (paramMethodParamsGroup.selectedGroupIndex != selectedIndex)
                {
                    paramMethodParamsGroup.selectedGroupIndex = selectedIndex
                    FileUtils.saveMethodParametersGroup(paramMethodParamsGroup, true)
                }
            }

            override fun onTabUnselected(tab: TabLayout.Tab)
            {
            }

            override fun onTabReselected(tab: TabLayout.Tab)
            {
            }
        })

        // 选中当前参数组对应的tab
        binding.tabLayout.getTabAt(currentIndex)?.select()

        val btnNext = mActivity?.findViewById(R.id.btnFunctionRight) as Button
        btnNext.visibility = View.GONE
    }

    override fun onDestroy()
    {
        super.onDestroy()

        // 退出该页面后，长按logo不进入工程师模式
        imgLogo?.setOnLongClickListener(null)
    }

    override fun onClick(v: View)
    {
        fullScreen(activity)

        when (v.id)
        {
            R.id.btnReturn -> replaceFragment(FragmentMain.newInstance(), "FragmentMain")
        }
    }

    override fun onLongClick(p0: View): Boolean
    {
        // 长按logo进入工程师模式
        if (p0.id == R.id.img_logo)
        {
            replaceFragment(FragmentMaintenance.newInstance(), "FragmentMaintenance")
        }
        return true
    }
}
