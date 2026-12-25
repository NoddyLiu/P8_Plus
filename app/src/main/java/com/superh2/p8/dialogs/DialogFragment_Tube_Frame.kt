package com.superh2.p8.dialogs


import android.app.AlertDialog
import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import com.superh2.library.myEntityCommon.Barcode
import com.superh2.library.myInterface.RenameListener
import com.superh2.library.myInterface.TubeFrameConfirmListener
import com.superh2.library.myView.CircleView
import com.superh2.library.utils.ViewUtils
import com.superh2.p8.R

/**
 * @description 试管扫码信息确认框
 * 显示所有试管（8组 x 8支）的扫码信息
 * 点击某个试管 → 重新扫描（补扫）该支试管
 * 长按某个试管 → 手工修正该试管的条码
 * @author Noddy
 */
class DialogFragment_Tube_Frame : DialogFragment()
{
    private lateinit var mContext: Context
    private var mTitle: String? = null
    private var mPositiveBtnStr: String? = null    // 确定按钮文本
    private var mNegativeBtnStr: String? = null    // 取消按钮文本
    private var mScannedTubeList: MutableList<Barcode> = mutableListOf()    // 已扫描试管List（直接引用，修改即时生效）
    private var mTubeFrameConfirmListener: TubeFrameConfirmListener? = null

    var isShow: Boolean = false

    companion object
    {
        fun newInstance() = DialogFragment_Tube_Frame()
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog
    {
        val builder = AlertDialog.Builder(activity)

        val inflater = requireActivity().layoutInflater
        val v = inflater.inflate(R.layout.dialog_fragment_tube_frame, null)

        val gridLayout_tube = v.findViewById(R.id.gridLayout_tube) as GridLayout

        // 标题字体大小
        val title = TextView(context)
        title.text = this.mTitle
        title.height = 50
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f)
        title.setTextColor(Color.BLACK)
        title.gravity = Gravity.CENTER
        builder.setCustomTitle(title)
                .setView(v)
                .setCancelable(false)
                .setPositiveButton(this.mPositiveBtnStr) { _, _ ->
                    dismissDialog()
                    mTubeFrameConfirmListener!!.clickedOk()
                }
                .setNegativeButton(this.mNegativeBtnStr) { _, _ ->
                    dismissDialog()
                    mTubeFrameConfirmListener!!.clickedCancel()
                }

        // 添加64支试管（8组 x 8支）
        for (i in 0..63)
        {
            val item = LinearLayout(context)
            item.orientation = LinearLayout.VERTICAL
            item.gravity = Gravity.CENTER_HORIZONTAL
            item.setPadding(2, 2, 2, 2)

            val circle = CircleView(mContext)
            circle.radius = 24f
            circle.textSize = 19f
            circle.text = (i + 1).toString()
            circle.isFill = mScannedTubeList.any { it.posIndex == i && !it.barcode.isNullOrEmpty() }
            item.addView(circle)

            val tvBarcode = TextView(context)
            tvBarcode.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f)
            tvBarcode.gravity = Gravity.CENTER
            tvBarcode.setSingleLine(true)
            tvBarcode.ellipsize = TextUtils.TruncateAt.END
            // 条码文字宽度超出部分截断，避免与相邻列粘连
            tvBarcode.layoutParams = LinearLayout.LayoutParams(50, LinearLayout.LayoutParams.WRAP_CONTENT)
            tvBarcode.text = mScannedTubeList.find { it.posIndex == i }?.barcode ?: ""
            item.addView(tvBarcode)

            // 点击该试管 → 重新扫描（已扫的重扫，没扫的补扫）
            item.setOnClickListener {
                dismissDialog()
                mTubeFrameConfirmListener!!.clickedRescan(i)
            }

            // 长按该试管 → 手工修正条码
            item.setOnLongClickListener {
                if (tvBarcode.text.isNullOrEmpty())
                {
                    Toast.makeText(mContext, getString(R.string.info_tube_not_scanned_cannot_edit), Toast.LENGTH_SHORT).show()
                    return@setOnLongClickListener true
                }

                DialogFragment_Edit_Barcode.newInstance().setDialogContent(getString(R.string.info_input_barcode_new), i, tvBarcode.text.toString(), getString(R.string.confirm), getString(R.string.cancel), object : RenameListener
                {
                    override fun confirm(index: Int, newValue: String)
                    {
                        // 直接改实体，界面与实际数据保持一致
                        mScannedTubeList.firstOrNull { it.posIndex == index }?.barcode = newValue.trim()
                        tvBarcode.text = newValue.trim()
                    }

                    override fun cancel()
                    {
                    }
                }).show(parentFragmentManager, null)
                true
            }

            val row = i % 8
            val col = i / 8
            val layoutParams = GridLayout.LayoutParams(GridLayout.spec(row, GridLayout.CENTER), GridLayout.spec(col, GridLayout.CENTER))
            gridLayout_tube.addView(item, layoutParams)
        }

        val alertDialog = builder.create()
        // 暂时FragmentDialog失去焦点，弹出FragmentDialog后，永久隐藏navigation bar. edited by liuja 2017-10-07
        alertDialog.window!!.addFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE)

        return alertDialog
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View?
    {
        // 点击弹出框外部不消失
        requireDialog().setCanceledOnTouchOutside(false)
        return super.onCreateView(inflater, container, savedInstanceState)
    }

    override fun onResume()
    {
        super.onResume()

        isShow = true

        // 禁止主界面控件点击：避免用户在确认框还开着时去点"重新扫描试管二维码"等按钮
        val view = requireActivity().window.decorView as FrameLayout
        ViewUtils.setSubControlsClickable(view, false)
    }

    override fun onDestroy()
    {
        super.onDestroy()

        isShow = false

        // 恢复主界面控件点击
        val view = requireActivity().window.decorView as FrameLayout
        ViewUtils.setSubControlsClickable(view, true)
    }

    /**
     * 取消Dialog
     */
    fun dismissDialog()
    {
        isShow = false
        dismiss()
    }

    /**
     * 设置内容
     * @param context 上下文
     * @param title 标题
     * @param positiveBtnStr 确定按钮文本
     * @param negativeBtnStr 取消按钮文本
     * @param scannedTubeList 已扫描试管List
     * @param tubeFrameConfirmListener 监听接口
     */
    fun setDialogContent(context: Context, title: String?, positiveBtnStr: String, negativeBtnStr: String, scannedTubeList: MutableList<Barcode>, tubeFrameConfirmListener: TubeFrameConfirmListener): DialogFragment_Tube_Frame
    {
        this.mContext = context
        this.mTitle = title
        this.mPositiveBtnStr = positiveBtnStr
        this.mNegativeBtnStr = negativeBtnStr
        this.mScannedTubeList = scannedTubeList
        this.mTubeFrameConfirmListener = tubeFrameConfirmListener

        return this
    }
}