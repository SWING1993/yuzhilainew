package com.sharker.ui.lesson.adapter;

//public class BrowseAdapter extends BaseQuickAdapter<LelinkServiceInfo, BaseViewHolder> {
//    private List<LelinkServiceInfo> selectedItems;
//
//    public BrowseAdapter() {
//        super(R.layout.item_link_source);
//    }
//
//    @Override
//    protected void convert(@NonNull BaseViewHolder helper, LelinkServiceInfo item) {
//        if (selectedItems != null && isContain(selectedItems, item)) {
//            helper.setChecked(R.id.iv_state, true);
//        } else {
//            helper.setChecked(R.id.iv_state, false);
//        }
//        helper.setText(R.id.tv_title, item.getName());
//    }
//
//    private boolean isContain(List<LelinkServiceInfo> data, LelinkServiceInfo item) {
//        for (LelinkServiceInfo temp : data) {
//            if (item != null && temp != null && TextUtils.equals(item.getName(), temp.getName())) {
//                return true;
//            }
//        }
//        return false;
//    }
//
//    public void setLink(List<LelinkServiceInfo> selectedItems) {
//        this.selectedItems = selectedItems;
//    }
//}
