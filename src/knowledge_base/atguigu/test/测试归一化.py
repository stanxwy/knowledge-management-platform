"""
验证BGE-M3稀疏向量L2归一化是否必要。

对比两种方案：
A 当前写入方式（文档向量不归一化）：分数 = IP(q/|q|, d)，只归一化查询侧
B 建议写入方式（文档向量归一化）：分数 = IP(q/|q|, d/|d|) = cos(q, d)

实验1：长短不一的业务文档，看排名是否变化
实验2：同一内容按倍数拼接，看分数是否随篇幅膨胀
"""

import numpy as np

from atguigu.utils.embedding_utils import get_bge_m3_ef, normalize_sparse_vector


QUERY = "HAK180烫金机怎么调温度"

DOCUMENTS = [
    ("短-高度相关", "HAK180烫金机温度设置在80至120摄氏度之间。"),
    ("短-相关", "烫金机预热约三分钟后即可开始工作。"),
    ("中-高度相关", "Brother HAK180烫金机的温度旋钮位于机身右侧，顺时针旋转可以提高温度，面板会显示当前温度值。"),
    ("长-高度相关", "Brother HAK180 烫金机操作与温度设置完整说明：接通电源并打开主机开关后，设备进入预热状态。"
                   "将温度旋钮从初始位置缓慢调整到目标温度，面板会实时显示当前温度。不同材料的推荐温度如下："
                   "普通纸张80至95摄氏度，覆膜纸张95至110摄氏度，特殊材料最高不超过120摄氏度。预热完成后，"
                   "将待烫印物品放入工作台，调整定位挡板，确认位置无误后按下烫印按钮。若温度过高，可能导致材料变形"
                   "或烫印图案发糊，请适当降低温度并延长预热时间。"),
    ("中-弱相关", "烫金纸的选型需要根据承印材料和白度要求确定。"),
    ("短-无关", "今天食堂的午饭是红烧肉和青菜。"),
]

LENGTH_BASE = "HAK180烫金机温度设置在80至120摄氏度之间。"


def sparse_row_to_dict(row):
    return {int(k): float(v) for k, v in zip(row.indices, row.data)}


def l2_norm(sparse_vec):
    if not sparse_vec:
        return 0.0
    return float(np.linalg.norm(np.array(list(sparse_vec.values()), dtype=np.float64)))


def inner_product(left, right):
    # 只遍历较短的dict，避免全量key扫描
    if len(left) > len(right):
        left, right = right, left
    return sum(value * right.get(key, 0.0) for key, value in left.items())


def encode_sparse(model, texts):
    return [sparse_row_to_dict(row) for row in model.encode_documents(texts)["sparse"]]


def print_rank_table(title, names, raw_docs, query_normalized):
    print(f"\n{title}")
    print(f"{'文档':<18}{'原始范数':>10}{'A-不归一化':>14}{'A排名':>8}{'B-归一化':>12}{'B排名':>8}")

    score_a = {}
    score_b = {}
    for name, raw_doc in zip(names, raw_docs):
        normalized_doc = normalize_sparse_vector(raw_doc)
        score_a[name] = inner_product(query_normalized, raw_doc)
        score_b[name] = inner_product(query_normalized, normalized_doc)

    order_a = sorted(score_a, key=score_a.get, reverse=True)
    order_b = sorted(score_b, key=score_b.get, reverse=True)
    rank_a = {name: index + 1 for index, name in enumerate(order_a)}
    rank_b = {name: index + 1 for index, name in enumerate(order_b)}

    for name, raw_doc in zip(names, raw_docs):
        print(f"{name:<18}{l2_norm(raw_doc):>10.3f}{score_a[name]:>14.6f}{rank_a[name]:>8}"
              f"{score_b[name]:>12.6f}{rank_b[name]:>8}")

    print("A排序: " + " > ".join(order_a))
    print("B排序: " + " > ".join(order_b))
    changed = [name for name in names if rank_a[name] != rank_b[name]]
    print(f"排名变化: {'无' if not changed else ', '.join(changed)}")


def main():
    model = get_bge_m3_ef()

    query_normalized = normalize_sparse_vector(encode_sparse(model, [QUERY])[0])

    names = [name for name, _ in DOCUMENTS]
    raw_docs = encode_sparse(model, [text for _, text in DOCUMENTS])
    print_rank_table("实验1：不同长度文档检索对比", names, raw_docs, query_normalized)

    length_names = [f"内容x{multiple}" for multiple in (1, 2, 4, 8)]
    length_docs = encode_sparse(model, [LENGTH_BASE * multiple for multiple in (1, 2, 4, 8)])
    print_rank_table("实验2：同一内容篇幅翻倍对比", length_names, length_docs, query_normalized)


if __name__ == "__main__":
    main()